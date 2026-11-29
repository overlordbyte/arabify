package uz.arabify.admin;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.arabify.auth.CurrentUser;
import uz.arabify.auth.TokenService;
import uz.arabify.common.ApiException;

/** Admin panelga kirish: login va parol. 5 marta xato kiritilsa akkaunt 15 daqiqaga qulflanadi. */
@RestController
@RequestMapping("/api/admin/auth")
public class AdminAuthController {

    private static final int MAX_FAILED = 5;

    private final AdminRepository admins;
    private final PasswordEncoder passwords;
    private final TokenService tokens;
    private final AuditService audit;
    private final String dummyHash;

    public AdminAuthController(AdminRepository admins, PasswordEncoder passwords, TokenService tokens, AuditService audit) {
        this.dummyHash = passwords.encode("arabify-dummy-password");
        this.admins = admins;
        this.passwords = passwords;
        this.tokens = tokens;
        this.audit = audit;
    }

    public record LoginRequest(@NotBlank @Size(max = 60) String username, @NotBlank @Size(max = 100) String password) {
    }

    public record LoginResponse(String token, AdminView admin) {
    }

    public record ChangePasswordRequest(@NotBlank String currentPassword, @NotBlank @Size(min = 10, max = 100) String newPassword) {
    }

    @PostMapping("/login")
    @Transactional(noRollbackFor = ApiException.class)
    public LoginResponse login(@Valid @RequestBody LoginRequest body) {
        ApiException wrong = new ApiException(HttpStatus.UNAUTHORIZED, "Login yoki parol noto'g'ri");
        Admin admin = admins.lockByUsername(body.username().trim()).orElse(null);
        if (admin == null) {
            // Login mavjud emasligini vaqt bo'yicha ham bildirmaslik uchun baribir parolni tekshiramiz
            passwords.matches(body.password(), dummyHash);
            throw wrong;
        }
        if (admin.getLockedUntil() != null && admin.getLockedUntil().isAfter(Instant.now())) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Ko'p marta xato kiritildi. 15 daqiqadan keyin urinib ko'ring");
        }
        if (!passwords.matches(body.password(), admin.getPasswordHash())) {
            admin.setFailedAttempts(admin.getFailedAttempts() + 1);
            if (admin.getFailedAttempts() >= MAX_FAILED) {
                admin.setLockedUntil(Instant.now().plus(15, ChronoUnit.MINUTES));
                admin.setFailedAttempts(0);
            }
            throw wrong;
        }
        if (!admin.isActive()) {
            throw ApiException.forbidden("Akkaunt o'chirilgan");
        }
        admin.setFailedAttempts(0);
        admin.setLockedUntil(null);
        admin.setLastLoginAt(Instant.now());
        audit.write(admin.getId(), admin.getUsername(), "LOGIN", "", "");
        return new LoginResponse(tokens.adminAccessToken(admin.getId(), admin.getRole(), admin.getTokenVersion()), AdminView.of(admin));
    }

    @GetMapping("/me")
    public AdminView me() {
        return AdminView.of(current());
    }

    @PostMapping("/password")
    @Transactional
    public ResponseEntity<LoginResponse> changePassword(@Valid @RequestBody ChangePasswordRequest body) {
        Admin admin = current();
        if (!passwords.matches(body.currentPassword(), admin.getPasswordHash())) {
            throw ApiException.badRequest("Joriy parol noto'g'ri");
        }
        admin.setPasswordHash(passwords.encode(body.newPassword()));
        admin.bumpTokenVersion();
        audit.log("CHANGE_OWN_PASSWORD", "admin #" + admin.getId(), "");
        // Eski token endi ishlamaydi, yangisini qaytaramiz
        return ResponseEntity.ok(new LoginResponse(tokens.adminAccessToken(admin.getId(), admin.getRole(), admin.getTokenVersion()), AdminView.of(admin)));
    }

    private Admin current() {
        return admins.findById(CurrentUser.adminId()).orElseThrow(() -> ApiException.notFound("Admin topilmadi"));
    }
}
