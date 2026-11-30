package uz.arabify.admin;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.arabify.auth.CurrentUser;

/** Joriy admin nomidan audit yozuvi qo'shadi. */
@Service
public class AuditService {

    private final AuditLogRepository logs;
    private final AdminRepository admins;

    public AuditService(AuditLogRepository logs, AdminRepository admins) {
        this.logs = logs;
        this.admins = admins;
    }

    @Transactional
    public void log(String action, String target, String details) {
        Long adminId = CurrentUser.adminId();
        String name = admins.findById(adminId).map(Admin::getUsername).orElse("?");
        write(adminId, name, action, target, details);
    }

    @Transactional
    public void write(Long adminId, String adminName, String action, String target, String details) {
        AuditLog entry = new AuditLog();
        entry.setAdminId(adminId);
        entry.setAdminName(adminName);
        entry.setAction(action);
        entry.setTarget(target == null ? "" : target);
        entry.setDetails(details == null ? "" : details);
        logs.save(entry);
    }
}
