package uz.arabify.course;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {

    boolean existsByUserIdAndCourseIdAndStatus(Long userId, Long courseId, String status);

    Optional<Purchase> findFirstByUserIdAndCourseIdAndStatusIn(Long userId, Long courseId, List<String> statuses);

    List<Purchase> findByUserIdOrderByIdDesc(Long userId);

    @Query("select p from Purchase p where :status = '' or p.status = :status order by p.id desc")
    Page<Purchase> search(String status, Pageable pageable);

    long countByStatus(String status);

    boolean existsByCourseId(Long courseId);

    @Query("select coalesce(sum(p.amount), 0) from Purchase p where p.status = 'PAID'")
    long totalRevenue();

    @Query("select coalesce(sum(p.amount), 0) from Purchase p where p.status = 'PAID' and p.paidAt >= :since")
    long revenueSince(Instant since);

    @Query("select p from Purchase p where p.status = 'PAID' and p.paidAt >= :since")
    List<Purchase> paidSince(Instant since);
}
