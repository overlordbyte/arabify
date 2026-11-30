package uz.arabify.auth;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.arabify.auth.AuthDtos.StartResponse;
import uz.arabify.auth.AuthDtos.TokensResponse;
import uz.arabify.auth.AuthDtos.UserInfo;
import uz.arabify.common.ApiException;
import uz.arabify.common.Phones;
import uz.arabify.common.Secrets;
import uz.arabify.config.AppProperties;
import uz.arabify.user.User;
import uz.arabify.user.UserRepository;

/**
 * Ilova tomonidagi kirish jarayoni.
 *
 * 1. start:  ilova raqamni yuboradi, biz login token va botga havola qaytaramiz.
 * 2. (bot):  foydalanuvchi botda o'z raqamini ulashadi, bot kod yuboradi (TelegramBot klassida).
 * 3. verify: ilova login token va kodni yuboradi, biz access va refresh token beramiz.
 */
@Service
public class AuthService {

    public static final Duration REQUEST_LIFETIME = Duration.ofMinutes(10);
    public static final Duration CODE_LIFETIME = Duration.ofMinutes(5);
    public static final int MAX_CODE_ATTEMPTS = 5;
    public static final int MAX_CODES_PER_PHONE = 3;    // 10 daqiqada yuborilgan kodlar
    public static final int MAX_STARTS_PER_IP = 20;     // 10 daqiqada

    private final LoginRequestRepository loginRequests;
    private final RefreshTokenRepository refreshTokens;
    private final UserRepository users;
    private final TokenService tokens;
    private final Secrets secrets;
    private final AppProperties props;

    public AuthService(LoginRequestRepository loginRequests, RefreshTokenRepository refreshTokens, UserRepository users,
                       TokenService tokens, Secrets secrets, AppProperties props) {
        this.loginRequests = loginRequests;
        this.refreshTokens = refreshTokens;
        this.users = users;
        this.tokens = tokens;
        this.secrets = secrets;
        this.props = props;
    }

    @Transactional
    public StartResponse start(String rawPhone, String clientIp) {
        String phone = Phones.normalize(rawPhone);
        if (phone == null) {
            throw ApiException.badRequest("Telefon raqami noto'g'ri");
        }

        Instant tenMinutesAgo = Instant.now().minus(10, ChronoUnit.MINUTES);
        // Faqat haqiqatan yuborilgan kodlarni sanaymiz: aks holda begona odam
        // boshqaning raqamini qayta-qayta kiritib, egasining kirishini to'sib qo'yardi
        if (loginRequests.countByPhoneAndCodeSentAtAfter(phone, tenMinutesAgo) >= MAX_CODES_PER_PHONE) {
            throw ApiException.tooManyRequests("Juda ko'p urinish. 10 daqiqadan keyin qayta urinib ko'ring");
        }
        if (loginRequests.countByClientIpAndCreatedAtAfter(clientIp, tenMinutesAgo) >= MAX_STARTS_PER_IP) {
            throw ApiException.tooManyRequests("Juda ko'p urinish. Birozdan keyin qayta urinib ko'ring");
        }

        String loginToken = secrets.randomToken(32);
        LoginRequest request = new LoginRequest();
        request.setPublicId(secrets.randomToken(16));
        request.setTokenHash(secrets.hash(loginToken));
        request.setPhone(phone);
        request.setClientIp(clientIp);
        request.setExpiresAt(Instant.now().plus(REQUEST_LIFETIME));
        loginRequests.save(request);

        String botUrl = "https://t.me/" + props.telegram().botUsername() + "?start=" + request.getPublicId();
        return new StartResponse(loginToken, botUrl, REQUEST_LIFETIME.toSeconds());
    }

    /** Ilova "kod yuborildimi?" deb so'rashi uchun. */
    @Transactional(readOnly = true)
    public String status(String loginToken) {
        LoginRequest request = loginRequests.findByTokenHash(secrets.hash(loginToken))
                .orElseThrow(() -> ApiException.notFound("Urinish topilmadi"));
        if (request.isExpired() && !LoginRequest.USED.equals(request.getStatus())) {
            return "EXPIRED";
        }
        return request.getStatus();
    }

    // Xato bo'lsa ham urinishlar soni saqlanib qolishi kerak, shuning uchun ApiException da rollback qilinmaydi
    @Transactional(noRollbackFor = ApiException.class)
    public TokensResponse verify(String loginToken, String code) {
        LoginRequest request = loginRequests.lockByTokenHash(secrets.hash(loginToken))
                .orElseThrow(() -> ApiException.badRequest("Urinish topilmadi. Qaytadan boshlang"));

        if (!LoginRequest.CODE_SENT.equals(request.getStatus())) {
            throw ApiException.badRequest("Kod hali yuborilmagan yoki allaqachon ishlatilgan");
        }
        if (request.isExpired() || request.getCodeSentAt().plus(CODE_LIFETIME).isBefore(Instant.now())) {
            request.setStatus(LoginRequest.FAILED);
            throw ApiException.badRequest("Kod muddati o'tgan. Qaytadan boshlang");
        }

        if (!Secrets.safeEquals(request.getCodeHash(), secrets.hash(code))) {
            request.setAttempts(request.getAttempts() + 1);
            if (request.getAttempts() >= MAX_CODE_ATTEMPTS) {
                request.setStatus(LoginRequest.FAILED);
                throw ApiException.badRequest("Kod ko'p marta noto'g'ri kiritildi. Qaytadan boshlang");
            }
            throw ApiException.badRequest("Kod noto'g'ri");
        }

        request.setStatus(LoginRequest.USED);
        User user = findOrCreateUser(request.getPhone(), request.getTelegramUserId());
        if (user.isBlocked()) {
            throw ApiException.forbidden("Akkaunt bloklangan");
        }
        user.setLastLoginAt(Instant.now());
        return issueTokens(user);
    }

    @Transactional(noRollbackFor = ApiException.class)
    public TokensResponse refresh(String refreshToken) {
        RefreshToken stored = refreshTokens.lockByTokenHash(secrets.hash(refreshToken))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Qaytadan kiring"));
        if (stored.isRevoked()) {
            // Bekor qilingan token qayta ishlatildi: ehtimol o'g'irlangan. Hamma sessiyalarni yopamiz.
            refreshTokens.revokeAllForUser(stored.getUserId());
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Qaytadan kiring");
        }
        if (stored.getExpiresAt().isBefore(Instant.now())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Qaytadan kiring");
        }
        User user = users.findById(stored.getUserId())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Qaytadan kiring"));
        if (user.isBlocked()) {
            throw ApiException.forbidden("Akkaunt bloklangan");
        }
        // Har safar yangi refresh token beriladi, eskisi bekor bo'ladi
        stored.setRevoked(true);
        return issueTokens(user);
    }

    @Transactional
    public void logout(String refreshToken) {
        refreshTokens.findByTokenHash(secrets.hash(refreshToken)).ifPresent(t -> t.setRevoked(true));
    }

    private User findOrCreateUser(String phone, Long telegramUserId) {
        // Shu Telegram akkaunt avval boshqa raqamga bog'langan bo'lsa, o'sha bog'lanishni olib tashlaymiz
        users.findByTelegramUserId(telegramUserId)
                .filter(other -> !other.getPhone().equals(phone))
                .ifPresent(other -> {
                    other.setTelegramUserId(null);
                    users.saveAndFlush(other);
                });

        User user = users.findByPhone(phone).orElseGet(() -> {
            User created = new User();
            created.setPhone(phone);
            return created;
        });
        user.setTelegramUserId(telegramUserId);
        return users.save(user);
    }

    private TokensResponse issueTokens(User user) {
        String refreshValue = secrets.randomToken(32);
        RefreshToken refresh = new RefreshToken();
        refresh.setUserId(user.getId());
        refresh.setTokenHash(secrets.hash(refreshValue));
        refresh.setExpiresAt(Instant.now().plus(props.refreshTokenDays(), ChronoUnit.DAYS));
        refreshTokens.save(refresh);

        String access = tokens.userAccessToken(user.getId());
        UserInfo info = new UserInfo(user.getId(), user.getPhone(), user.getFullName());
        return new TokensResponse(access, refreshValue, tokens.accessTokenSeconds(), info);
    }

    /** Eski urinishlarni har kecha o'chiradi (ular faqat cheklov hisoblash uchun kerak edi). */
    @Scheduled(cron = "0 0 4 * * *")
    @Transactional
    public void cleanup() {
        loginRequests.deleteOlderThan(Instant.now().minus(7, ChronoUnit.DAYS));
    }
}
