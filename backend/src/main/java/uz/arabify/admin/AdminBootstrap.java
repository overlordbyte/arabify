package uz.arabify.admin;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import uz.arabify.config.AppProperties;

/** Adminlar jadvali bo'sh bo'lsa, FIRST_ADMIN_USERNAME va FIRST_ADMIN_PASSWORD bilan birinchi adminni yaratadi. */
@Component
public class AdminBootstrap {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    private final AdminRepository admins;
    private final PasswordEncoder passwords;
    private final AppProperties props;

    public AdminBootstrap(AdminRepository admins, PasswordEncoder passwords, AppProperties props) {
        this.admins = admins;
        this.passwords = passwords;
        this.props = props;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void createFirstAdmin() {
        if (admins.count() > 0) {
            return;
        }
        String password = props.firstAdminPassword();
        if (password == null || password.length() < 10 || uz.arabify.config.SecretCheck.isPlaceholder(password)) {
            log.warn("Hali birorta admin yo'q. FIRST_ADMIN_PASSWORD (kamida 10 belgi) bering va serverni qayta ishga tushiring.");
            return;
        }
        Admin admin = new Admin();
        admin.setUsername(props.firstAdminUsername());
        admin.setPasswordHash(passwords.encode(password));
        admin.setFullName("Bosh admin");
        admin.setRole(Admin.ADMIN);
        admins.save(admin);
        log.info("Birinchi admin yaratildi: {}", admin.getUsername());
    }
}
