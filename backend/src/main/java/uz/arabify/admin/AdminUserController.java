package uz.arabify.admin;

import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uz.arabify.auth.RefreshTokenRepository;
import uz.arabify.common.ApiException;
import uz.arabify.common.PageResponse;
import uz.arabify.course.CourseRepository;
import uz.arabify.course.PurchaseRepository;
import uz.arabify.user.User;
import uz.arabify.user.UserRepository;

/** Ilova foydalanuvchilari. Faqat ADMIN roli uchun. */
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserRepository users;
    private final PurchaseRepository purchases;
    private final CourseRepository courses;
    private final RefreshTokenRepository refreshTokens;
    private final AuditService audit;

    public AdminUserController(UserRepository users, PurchaseRepository purchases, CourseRepository courses,
                               RefreshTokenRepository refreshTokens, AuditService audit) {
        this.users = users;
        this.purchases = purchases;
        this.courses = courses;
        this.refreshTokens = refreshTokens;
        this.audit = audit;
    }

    public record UserRow(Long id, String phone, String fullName, boolean telegramLinked, boolean blocked,
                          Instant createdAt, Instant lastLoginAt) {

        static UserRow of(User u) {
            return new UserRow(u.getId(), u.getPhone(), u.getFullName(), u.getTelegramUserId() != null, u.isBlocked(),
                    u.getCreatedAt(), u.getLastLoginAt());
        }
    }

    public record UserPurchase(Long id, Long courseId, String courseTitle, long amount, String status, String provider,
                               Instant createdAt, Instant paidAt) {
    }

    public record UserDetail(UserRow user, List<UserPurchase> purchases) {
    }

    public record BlockRequest(boolean blocked) {
    }

    @GetMapping
    public PageResponse<UserRow> list(@RequestParam(defaultValue = "") String q,
                                      @RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        return PageResponse.of(users.search(q.trim(), pageable), UserRow::of);
    }

    @GetMapping("/{id}")
    public UserDetail get(@PathVariable Long id) {
        User user = users.findById(id).orElseThrow(() -> ApiException.notFound("Foydalanuvchi topilmadi"));
        List<UserPurchase> list = purchases.findByUserIdOrderByIdDesc(id).stream()
                .map(p -> new UserPurchase(p.getId(), p.getCourseId(),
                        courses.findById(p.getCourseId()).map(c -> c.getTitle()).orElse(""),
                        p.getAmount(), p.getStatus(), p.getProvider(), p.getCreatedAt(), p.getPaidAt()))
                .toList();
        return new UserDetail(UserRow.of(user), list);
    }

    @PostMapping("/{id}/block")
    @Transactional
    public UserRow block(@PathVariable Long id, @RequestBody BlockRequest body) {
        User user = users.findById(id).orElseThrow(() -> ApiException.notFound("Foydalanuvchi topilmadi"));
        user.setBlocked(body.blocked());
        if (body.blocked()) {
            refreshTokens.revokeAllForUser(id);
        }
        audit.log(body.blocked() ? "BLOCK_USER" : "UNBLOCK_USER", "user #" + id, user.getPhone());
        return UserRow.of(user);
    }
}
