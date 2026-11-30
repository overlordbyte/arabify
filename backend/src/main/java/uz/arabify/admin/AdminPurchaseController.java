package uz.arabify.admin;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
import uz.arabify.common.ApiException;
import uz.arabify.common.PageResponse;
import uz.arabify.course.Course;
import uz.arabify.course.CourseRepository;
import uz.arabify.course.Purchase;
import uz.arabify.course.PurchaseRepository;
import uz.arabify.user.UserRepository;

/**
 * Xaridlar. Faqat ADMIN roli uchun.
 * To'lov tizimi ulanmaguncha admin to'lovni shu yerda tasdiqlaydi yoki kursni qo'lda ochib beradi.
 */
@RestController
@RequestMapping("/api/admin/purchases")
public class AdminPurchaseController {

    private final PurchaseRepository purchases;
    private final CourseRepository courses;
    private final UserRepository users;
    private final AuditService audit;

    public AdminPurchaseController(PurchaseRepository purchases, CourseRepository courses, UserRepository users, AuditService audit) {
        this.purchases = purchases;
        this.courses = courses;
        this.users = users;
        this.audit = audit;
    }

    public record PurchaseRow(Long id, Long userId, String userPhone, Long courseId, String courseTitle, long amount,
                              String status, String provider, String note, Instant createdAt, Instant paidAt) {
    }

    public record GrantRequest(@NotNull Long userId, @NotNull Long courseId, @Size(max = 255) String note) {
    }

    @GetMapping
    public PageResponse<PurchaseRow> list(@RequestParam(defaultValue = "") String status,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        return PageResponse.of(purchases.search(status.trim(), pageable), this::toRow);
    }

    /** To'lov qabul qilindi: kurs foydalanuvchiga ochiladi. */
    @PostMapping("/{id}/confirm")
    @Transactional
    public PurchaseRow confirm(@PathVariable Long id) {
        Purchase purchase = find(id);
        requireStatus(purchase, Purchase.PENDING);
        purchase.setStatus(Purchase.PAID);
        purchase.setPaidAt(Instant.now());
        audit.log("CONFIRM_PURCHASE", "purchase #" + id, purchase.getAmount() + " so'm");
        return toRow(purchase);
    }

    @PostMapping("/{id}/cancel")
    @Transactional
    public PurchaseRow cancel(@PathVariable Long id) {
        Purchase purchase = find(id);
        requireStatus(purchase, Purchase.PENDING);
        purchase.setStatus(Purchase.CANCELLED);
        audit.log("CANCEL_PURCHASE", "purchase #" + id, "");
        return toRow(purchase);
    }

    /** Pul qaytarildi: kurs yopiladi. */
    @PostMapping("/{id}/refund")
    @Transactional
    public PurchaseRow refund(@PathVariable Long id) {
        Purchase purchase = find(id);
        requireStatus(purchase, Purchase.PAID);
        purchase.setStatus(Purchase.REFUNDED);
        audit.log("REFUND_PURCHASE", "purchase #" + id, purchase.getAmount() + " so'm");
        return toRow(purchase);
    }

    /** Kursni to'lovsiz ochib berish (sovg'a, hamkor va hokazo). */
    @PostMapping("/grant")
    @Transactional
    public PurchaseRow grant(@Valid @RequestBody GrantRequest body) {
        users.findById(body.userId()).orElseThrow(() -> ApiException.notFound("Foydalanuvchi topilmadi"));
        Course course = courses.findById(body.courseId()).orElseThrow(() -> ApiException.notFound("Kurs topilmadi"));
        Purchase existing = purchases.findFirstByUserIdAndCourseIdAndStatusIn(
                body.userId(), body.courseId(), List.of(Purchase.PENDING, Purchase.PAID)).orElse(null);
        if (existing != null && Purchase.PAID.equals(existing.getStatus())) {
            throw ApiException.badRequest("Bu kurs foydalanuvchida allaqachon ochiq");
        }
        if (existing != null) {
            existing.setStatus(Purchase.CANCELLED);
            purchases.saveAndFlush(existing);
        }
        Purchase purchase = new Purchase();
        purchase.setUserId(body.userId());
        purchase.setCourseId(course.getId());
        purchase.setAmount(0);
        purchase.setProvider("MANUAL");
        purchase.setStatus(Purchase.PAID);
        purchase.setPaidAt(Instant.now());
        purchase.setNote(body.note() == null ? "" : body.note().trim());
        purchases.save(purchase);
        audit.log("GRANT_COURSE", "user #" + body.userId(), course.getTitle());
        return toRow(purchase);
    }

    private Purchase find(Long id) {
        return purchases.findById(id).orElseThrow(() -> ApiException.notFound("Xarid topilmadi"));
    }

    private void requireStatus(Purchase purchase, String status) {
        if (!status.equals(purchase.getStatus())) {
            throw ApiException.badRequest("Bu amal faqat " + status + " holatidagi xarid uchun");
        }
    }

    private PurchaseRow toRow(Purchase p) {
        String phone = users.findById(p.getUserId()).map(u -> u.getPhone()).orElse("");
        String title = courses.findById(p.getCourseId()).map(Course::getTitle).orElse("");
        return new PurchaseRow(p.getId(), p.getUserId(), phone, p.getCourseId(), title, p.getAmount(), p.getStatus(),
                p.getProvider(), p.getNote(), p.getCreatedAt(), p.getPaidAt());
    }
}
