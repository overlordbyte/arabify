package uz.arabify.admin;

import java.time.Instant;

/** Admin haqida ma'lumot (parol hashisiz). */
public record AdminView(Long id, String username, String fullName, String role, boolean active, Instant lastLoginAt, Instant createdAt) {

    public static AdminView of(Admin a) {
        return new AdminView(a.getId(), a.getUsername(), a.getFullName(), a.getRole(), a.isActive(), a.getLastLoginAt(), a.getCreatedAt());
    }
}
