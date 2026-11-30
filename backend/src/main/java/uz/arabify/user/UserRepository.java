package uz.arabify.user;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByPhone(String phone);

    Optional<User> findByTelegramUserId(Long telegramUserId);

    long countByCreatedAtAfter(Instant time);

    @Query("select u.createdAt from User u where u.createdAt >= :since")
    List<Instant> createdTimesSince(Instant since);

    @Query("""
            select u from User u
            where :q = '' or u.phone like concat('%', :q, '%') or lower(u.fullName) like lower(concat('%', :q, '%'))
            order by u.id desc
            """)
    Page<User> search(String q, Pageable pageable);
}
