package uz.arabify.admin;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.arabify.auth.CurrentUser;
import uz.arabify.common.ApiException;

/** Adminlarni boshqarish. Faqat ADMIN roli uchun (SecurityConfig). */
@RestController
@RequestMapping("/api/admin/admins")
public class AdminAccountController {

    private final AdminRepository admins;
    private final PasswordEncoder passwords;
    private final AuditService audit;

    public AdminAccountController(AdminRepository admins, PasswordEncoder passwords, AuditService audit) {
        this.admins = admins;
        this.passwords = passwords;
        this.audit = audit;
    }

    public record CreateRequest(
            @NotBlank @Pattern(regexp = "[a-zA-Z0-9_.]{3,60}", message = "faqat lotin harflari, raqam, _ va .") String username,
            @Size(max = 120) String fullName,
            @NotBlank @Pattern(regexp = "ADMIN|EDITOR") String role,
            @NotBlank @Size(min = 10, max = 100) String password) {
    }

    public record UpdateRequest(@Size(max = 120) String fullName, @NotBlank @Pattern(regexp = "ADMIN|EDITOR") String role, boolean active) {
    }

    public record PasswordRequest(@NotBlank @Size(min = 10, max = 100) String password) {
    }

    @GetMapping
    public List<AdminView> list() {
        return admins.findAllByOrderByIdAsc().stream().map(AdminView::of).toList();
    }

    @PostMapping
    @Transactional
    public AdminView create(@Valid @RequestBody CreateRequest body) {
        if (admins.existsByUsername(body.username())) {
            throw ApiException.badRequest("Bunday login band");
        }
        Admin admin = new Admin();
        admin.setUsername(body.username());
        admin.setFullName(body.fullName() == null ? "" : body.fullName().trim());
        admin.setRole(body.role());
        admin.setPasswordHash(passwords.encode(body.password()));
        admins.save(admin);
        audit.log("CREATE_ADMIN", "admin #" + admin.getId(), admin.getUsername() + " (" + admin.getRole() + ")");
        return AdminView.of(admin);
    }

    @PutMapping("/{id}")
    @Transactional
    public AdminView update(@PathVariable Long id, @Valid @RequestBody UpdateRequest body) {
        Admin admin = admins.findById(id).orElseThrow(() -> ApiException.notFound("Admin topilmadi"));
        boolean removingAdminRights = Admin.ADMIN.equals(admin.getRole()) && admin.isActive()
                && (!body.active() || !Admin.ADMIN.equals(body.role()));
        if (removingAdminRights && admin.getId().equals(CurrentUser.adminId())) {
            throw ApiException.badRequest("O'zingizni o'chira yoki rolingizni pasaytira olmaysiz");
        }
        if (removingAdminRights && admins.countByRoleAndActiveTrue(Admin.ADMIN) <= 1) {
            throw ApiException.badRequest("Kamida bitta faol ADMIN qolishi kerak");
        }
        admin.setFullName(body.fullName() == null ? "" : body.fullName().trim());
        admin.setRole(body.role());
        admin.setActive(body.active());
        audit.log("UPDATE_ADMIN", "admin #" + id, "role=" + body.role() + ", active=" + body.active());
        return AdminView.of(admin);
    }

    @PostMapping("/{id}/password")
    @Transactional
    public ResponseEntity<Void> resetPassword(@PathVariable Long id, @Valid @RequestBody PasswordRequest body) {
        Admin admin = admins.findById(id).orElseThrow(() -> ApiException.notFound("Admin topilmadi"));
        admin.setPasswordHash(passwords.encode(body.password()));
        admin.bumpTokenVersion();
        admin.setLockedUntil(null);
        admin.setFailedAttempts(0);
        audit.log("RESET_PASSWORD", "admin #" + id, admin.getUsername());
        return ResponseEntity.noContent().build();
    }
}
