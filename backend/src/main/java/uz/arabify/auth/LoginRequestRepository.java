package uz.arabify.auth;

import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.Collection;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface LoginRequestRepository extends JpaRepository<LoginRequest, Long> {

    Optional<LoginRequest> findByTokenHash(String tokenHash);

    /** Bir vaqtda kelgan ikki so'rov urinishlar sonini chetlab o'tmasligi uchun qatorni qulflaydi. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from LoginRequest r where r.tokenHash = :tokenHash")
    Optional<LoginRequest> lockByTokenHash(String tokenHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from LoginRequest r where r.publicId = :publicId")
    Optional<LoginRequest> lockByPublicId(String publicId);

    /** Shu Telegram akkaunt botda ochgan eng oxirgi faol urinish. */
    Optional<LoginRequest> findFirstByPendingTelegramUserIdAndStatusInOrderByIdDesc(Long telegramUserId, Collection<String> statuses);

    /** Shu raqamga oxirgi paytda nechta kod yuborilgan. */
    long countByPhoneAndCodeSentAtAfter(String phone, Instant time);

    long countByClientIpAndCreatedAtAfter(String clientIp, Instant time);

    @Modifying
    @Query("delete from LoginRequest r where r.createdAt < :time")
    int deleteOlderThan(Instant time);
}
