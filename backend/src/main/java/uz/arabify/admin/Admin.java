package uz.arabify.admin;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Admin panel foydalanuvchisi. Rol: ADMIN (hammasi) yoki EDITOR (faqat kontent). */
@Entity
@Table(name = "admins")
public class Admin {

    public static final String ADMIN = "ADMIN";
    public static final String EDITOR = "EDITOR";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String passwordHash;
    private String fullName = "";
    private String role = EDITOR;
    private boolean active = true;
    private int failedAttempts;
    private int tokenVersion;
    private Instant lockedUntil;
    private Instant lastLoginAt;
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public int getFailedAttempts() { return failedAttempts; }
    public void setFailedAttempts(int failedAttempts) { this.failedAttempts = failedAttempts; }
    public int getTokenVersion() { return tokenVersion; }
    /** Parol o'zgarganda chaqiriladi: oldin berilgan barcha tokenlar ishlamay qoladi. */
    public void bumpTokenVersion() { this.tokenVersion++; }
    public Instant getLockedUntil() { return lockedUntil; }
    public void setLockedUntil(Instant lockedUntil) { this.lockedUntil = lockedUntil; }
    public Instant getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(Instant lastLoginAt) { this.lastLoginAt = lastLoginAt; }
    public Instant getCreatedAt() { return createdAt; }
}
