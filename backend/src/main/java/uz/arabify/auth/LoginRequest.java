package uz.arabify.auth;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Bitta kirish urinishi.
 * Holatlar: WAITING_CONTACT (botda raqam kutilmoqda), CODE_SENT (kod yuborildi), USED (kirildi), FAILED.
 */
@Entity
@Table(name = "login_requests")
public class LoginRequest {

    public static final String WAITING_CONTACT = "WAITING_CONTACT";
    public static final String CODE_SENT = "CODE_SENT";
    public static final String USED = "USED";
    public static final String FAILED = "FAILED";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String publicId;
    private String tokenHash;
    private String phone;
    private String clientIp;
    private String status = WAITING_CONTACT;
    private Long pendingTelegramUserId;
    private Long telegramUserId;
    private String codeHash;
    private Instant codeSentAt;
    private int codeSendCount;
    private int attempts;
    private Instant createdAt = Instant.now();
    private Instant expiresAt;

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }

    public Long getId() { return id; }
    public String getPublicId() { return publicId; }
    public void setPublicId(String publicId) { this.publicId = publicId; }
    public String getTokenHash() { return tokenHash; }
    public void setTokenHash(String tokenHash) { this.tokenHash = tokenHash; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getClientIp() { return clientIp; }
    public void setClientIp(String clientIp) { this.clientIp = clientIp; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getPendingTelegramUserId() { return pendingTelegramUserId; }
    public void setPendingTelegramUserId(Long pendingTelegramUserId) { this.pendingTelegramUserId = pendingTelegramUserId; }
    public Long getTelegramUserId() { return telegramUserId; }
    public void setTelegramUserId(Long telegramUserId) { this.telegramUserId = telegramUserId; }
    public String getCodeHash() { return codeHash; }
    public void setCodeHash(String codeHash) { this.codeHash = codeHash; }
    public Instant getCodeSentAt() { return codeSentAt; }
    public void setCodeSentAt(Instant codeSentAt) { this.codeSentAt = codeSentAt; }
    public int getCodeSendCount() { return codeSendCount; }
    public void setCodeSendCount(int codeSendCount) { this.codeSendCount = codeSendCount; }
    public int getAttempts() { return attempts; }
    public void setAttempts(int attempts) { this.attempts = attempts; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
}
