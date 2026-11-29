package uz.arabify.admin;

import jakarta.persistence.LockModeType;
import java.util.List;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRepository extends JpaRepository<Admin, Long> {

    Optional<Admin> findByUsername(String username);

    /** Login paytida qulflaymiz: parallel urinishlar xato sanog'ini chetlab o'tmasin. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Admin a where a.username = :username")
    Optional<Admin> lockByUsername(String username);

    boolean existsByUsername(String username);

    List<Admin> findAllByOrderByIdAsc();

    long countByRoleAndActiveTrue(String role);
}
