package uz.arabify.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Kirish bilan bog'liq so'rov va javoblar. */
public final class AuthDtos {

    private AuthDtos() {
    }

    public record StartRequest(@NotBlank @Size(max = 32) String phone) {
    }

    /**
     * loginToken - ilova uni xavfsiz joyda saqlaydi va kod bilan birga qaytaradi.
     * botUrl     - ilova shu havolani ochadi, Telegram bot shu orqali urinishni taniydi.
     */
    public record StartResponse(String loginToken, String botUrl, long expiresInSeconds) {
    }

    public record StatusRequest(@NotBlank @Size(max = 100) String loginToken) {
    }

    public record StatusResponse(String status) {
    }

    public record VerifyRequest(
            @NotBlank @Size(max = 100) String loginToken,
            @NotBlank @Pattern(regexp = "\\d{6}", message = "kod 6 ta raqam bo'lishi kerak") String code) {
    }

    public record RefreshRequest(@NotBlank @Size(max = 100) String refreshToken) {
    }

    public record UserInfo(Long id, String phone, String fullName) {
    }

    public record TokensResponse(String accessToken, String refreshToken, long expiresInSeconds, UserInfo user) {
    }
}
