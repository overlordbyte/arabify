package uz.arabify.admin;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.arabify.content.LetterRepository;
import uz.arabify.content.WordRepository;
import uz.arabify.course.CourseRepository;
import uz.arabify.course.Purchase;
import uz.arabify.course.PurchaseRepository;
import uz.arabify.user.UserRepository;

/** Bosh sahifa uchun raqamlar va so'nggi 30 kunlik grafiklar. ADMIN va EDITOR uchun. */
@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    private static final ZoneId TASHKENT = ZoneId.of("Asia/Tashkent");

    private final UserRepository users;
    private final CourseRepository courses;
    private final PurchaseRepository purchases;
    private final WordRepository words;
    private final LetterRepository letters;

    public AdminDashboardController(UserRepository users, CourseRepository courses, PurchaseRepository purchases,
                                    WordRepository words, LetterRepository letters) {
        this.users = users;
        this.courses = courses;
        this.purchases = purchases;
        this.words = words;
        this.letters = letters;
    }

    public record DayValue(String date, long value) {
    }

    public record Dashboard(
            long users, long newUsers30d, long courses, long publishedCourses, long words, long letters,
            Long pendingPurchases, Long paidPurchases, Long revenueTotal, Long revenue30d,
            List<DayValue> signupsByDay, List<DayValue> revenueByDay) {
    }

    /** Pul bilan bog'liq raqamlar faqat ADMIN ga ko'rsatiladi, muharrir uchun null. */
    @GetMapping
    public Dashboard dashboard(Authentication auth) {
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        Instant since = LocalDate.now(TASHKENT).minusDays(29).atStartOfDay(TASHKENT).toInstant();

        Map<String, Long> signups = emptyDays();
        for (Instant createdAt : users.createdTimesSince(since)) {
            signups.merge(day(createdAt), 1L, Long::sum);
        }
        if (!isAdmin) {
            return new Dashboard(users.count(), users.countByCreatedAtAfter(since), courses.count(),
                    courses.findByPublishedTrueOrderByPositionAscIdAsc().size(), words.count(), letters.count(),
                    null, null, null, null, toList(signups), null);
        }
        Map<String, Long> revenue = emptyDays();
        for (Purchase p : purchases.paidSince(since)) {
            revenue.merge(day(p.getPaidAt()), p.getAmount(), Long::sum);
        }

        long publishedCount = courses.findByPublishedTrueOrderByPositionAscIdAsc().size();
        return new Dashboard(
                users.count(), users.countByCreatedAtAfter(since), courses.count(), publishedCount,
                words.count(), letters.count(),
                purchases.countByStatus(Purchase.PENDING), purchases.countByStatus(Purchase.PAID),
                purchases.totalRevenue(), purchases.revenueSince(since),
                toList(signups), toList(revenue));
    }

    private Map<String, Long> emptyDays() {
        Map<String, Long> map = new LinkedHashMap<>();
        LocalDate today = LocalDate.now(TASHKENT);
        for (int i = 29; i >= 0; i--) {
            map.put(today.minusDays(i).toString(), 0L);
        }
        return map;
    }

    private String day(Instant time) {
        return time.atZone(TASHKENT).toLocalDate().toString();
    }

    private List<DayValue> toList(Map<String, Long> map) {
        List<DayValue> list = new ArrayList<>();
        map.forEach((date, value) -> list.add(new DayValue(date, value)));
        return list;
    }
}
