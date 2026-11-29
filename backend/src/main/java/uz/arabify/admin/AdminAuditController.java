package uz.arabify.admin;

import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uz.arabify.common.PageResponse;

/** Adminlar qilgan o'zgarishlar tarixi. Faqat ADMIN roli uchun. */
@RestController
@RequestMapping("/api/admin/audit")
public class AdminAuditController {

    private final AuditLogRepository logs;

    public AdminAuditController(AuditLogRepository logs) {
        this.logs = logs;
    }

    @GetMapping
    public PageResponse<AuditLog> list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "50") int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 200));
        return PageResponse.of(logs.findAllByOrderByIdDesc(pageable), log -> log);
    }
}
