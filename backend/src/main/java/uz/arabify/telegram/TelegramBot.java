package uz.arabify.telegram;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.arabify.auth.LoginRequest;
import uz.arabify.auth.LoginRequestRepository;
import uz.arabify.common.Phones;
import uz.arabify.common.Secrets;
import uz.arabify.telegram.TelegramUpdate.Contact;
import uz.arabify.telegram.TelegramUpdate.Message;
import uz.arabify.user.UserRepository;

/**
 * Telegram botning javoblari.
 *
 * Raqamni faqat Telegram o'zi tasdiqlay oladi: foydalanuvchi "Raqamni ulashish" tugmasini bosganda
 * Telegram bizga shu akkauntning haqiqiy raqamini yuboradi. Ilovada kiritilgan raqam shunga mos
 * kelsagina kod yuboriladi. Aks holda kimdir boshqa odamning raqamini yozib, kodni o'ziga olardi.
 */
@Service
public class TelegramBot {

    public static final int MAX_CODES_PER_REQUEST = 3;

    private static final List<String> ACTIVE = List.of(LoginRequest.WAITING_CONTACT, LoginRequest.CODE_SENT);

    private final TelegramClient telegram;
    private final LoginRequestRepository loginRequests;
    private final UserRepository users;
    private final Secrets secrets;

    public TelegramBot(TelegramClient telegram, LoginRequestRepository loginRequests, UserRepository users, Secrets secrets) {
        this.telegram = telegram;
        this.loginRequests = loginRequests;
        this.users = users;
        this.secrets = secrets;
    }

    @Transactional
    public void handle(TelegramUpdate update) {
        Message message = update.message();
        if (message == null || message.from() == null || message.chat() == null) {
            return;
        }
        // Faqat bot bilan shaxsiy yozishmada ishlaymiz, guruhlarda emas
        if (!"private".equals(message.chat().type()) || message.from().isBot()) {
            return;
        }
        long chatId = message.chat().id();
        long telegramUserId = message.from().id();

        if (message.contact() != null) {
            onContact(chatId, telegramUserId, message.contact());
        } else if (message.text() != null && message.text().startsWith("/start ")) {
            onStart(chatId, telegramUserId, message.text().substring(7).trim());
        } else {
            telegram.sendText(chatId, """
                    Assalomu alaykum! Bu Arabify ilovasiga kirish boti.

                    Ilovada telefon raqamingizni kiriting va "Telegram orqali kod olish" tugmasini bosing. \
                    Ilova sizni shu yerga qaytaradi va bot kod yuboradi.""");
        }
    }

    /** Foydalanuvchi ilovadagi havola orqali botni ochdi: /start <publicId> */
    private void onStart(long chatId, long telegramUserId, String publicId) {
        Optional<LoginRequest> found = loginRequests.lockByPublicId(publicId);
        if (found.isEmpty() || found.get().isExpired() || !ACTIVE.contains(found.get().getStatus())) {
            telegram.sendText(chatId, "Bu havola eskirgan. Ilovada raqamingizni qaytadan kiriting.");
            return;
        }
        LoginRequest request = found.get();
        // Bu faqat "kontakt kimdan kutilmoqda" degan belgi. Tasdiqlangan akkaunt telegramUserId da, u faqat kod yuborilganda yoziladi.
        request.setPendingTelegramUserId(telegramUserId);

        // Bu Telegram akkaunt shu raqam bilan avval tasdiqlangan bo'lsa, raqamni qayta so'ramaymiz
        boolean knownPair = users.findByTelegramUserId(telegramUserId)
                .map(user -> user.getPhone().equals(request.getPhone()))
                .orElse(false);
        if (knownPair) {
            sendCode(chatId, telegramUserId, request);
            return;
        }

        telegram.askForContact(chatId, """
                Arabify'ga kirish uchun telefon raqamingizni tasdiqlang.

                Pastdagi <b>📱 Raqamni ulashish</b> tugmasini bosing. \
                Raqam ilovada kiritilgan raqam bilan bir xil bo'lishi kerak.""");
    }

    /** Foydalanuvchi "Raqamni ulashish" tugmasini bosdi. */
    private void onContact(long chatId, long telegramUserId, Contact contact) {
        // Boshqa odamning kontaktini yuborish mumkin, shuning uchun kontakt shu akkauntniki ekanini tekshiramiz
        if (contact.userId() == null || contact.userId() != telegramUserId) {
            telegram.sendText(chatId, "Iltimos, boshqa odamning emas, o'zingizning raqamingizni tugma orqali yuboring.");
            return;
        }

        Optional<LoginRequest> found = loginRequests
                .findFirstByPendingTelegramUserIdAndStatusInOrderByIdDesc(telegramUserId, ACTIVE)
                .flatMap(r -> loginRequests.lockByPublicId(r.getPublicId()));
        if (found.isEmpty() || found.get().isExpired()) {
            telegram.sendText(chatId, "Faol kirish urinishi topilmadi. Ilovada raqamingizni kiriting va qaytadan urinib ko'ring.");
            return;
        }
        LoginRequest request = found.get();

        String telegramPhone = Phones.normalize(contact.phoneNumber());
        if (telegramPhone == null || !telegramPhone.equals(request.getPhone())) {
            telegram.sendText(chatId, "Telegram'dagi raqamingiz ilovada kiritilgan raqamga mos kelmadi. "
                    + "Ilovada Telegram akkauntingiz ulangan raqamni kiriting.");
            return;
        }
        sendCode(chatId, telegramUserId, request);
    }

    /** verifiedTelegramUserId - raqami shu akkauntniki ekani tekshirilgan Telegram foydalanuvchi. */
    private void sendCode(long chatId, long verifiedTelegramUserId, LoginRequest request) {
        // Kod boshqa tasdiqlangan akkauntga yuborilgan bo'lsa, uni almashtirib bo'lmaydi
        if (request.getTelegramUserId() != null && request.getTelegramUserId() != verifiedTelegramUserId) {
            telegram.sendText(chatId, "Bu kirish urinishi boshqa akkauntga tegishli. Ilovada qaytadan boshlang.");
            return;
        }
        // Telegram bir xabarni qayta yuborsa, ikkinchi kod birinchisini buzmasligi uchun
        if (request.getCodeSentAt() != null && request.getCodeSentAt().isAfter(Instant.now().minusSeconds(30))) {
            return;
        }
        if (request.getCodeSendCount() >= MAX_CODES_PER_REQUEST) {
            telegram.sendText(chatId, "Kod juda ko'p marta so'raldi. Ilovada qaytadan boshlang.");
            return;
        }
        String code = secrets.randomCode();
        request.setCodeHash(secrets.hash(code));
        request.setCodeSentAt(Instant.now());
        request.setCodeSendCount(request.getCodeSendCount() + 1);
        request.setAttempts(0);
        request.setStatus(LoginRequest.CODE_SENT);
        request.setTelegramUserId(verifiedTelegramUserId);

        telegram.sendText(chatId, "Arabify kirish kodi: <code>" + code + "</code>\n\n"
                + "Kod 5 daqiqa amal qiladi. Uni hech kimga bermang, Arabify xodimlari ham hech qachon so'ramaydi.");
    }
}
