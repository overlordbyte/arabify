package uz.arabify.auth;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import uz.arabify.common.ApiException;

/** Joriy so'rovni yuborgan foydalanuvchi yoki admin id sini olish. */
public final class CurrentUser {

    private CurrentUser() {
    }

    /** Ilova foydalanuvchisining id si. */
    public static Long userId() {
        return idOfType(TokenService.TYPE_USER);
    }

    /** Adminning id si. */
    public static Long adminId() {
        return idOfType(TokenService.TYPE_ADMIN);
    }

    private static Long idOfType(String type) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Jwt jwt && type.equals(jwt.getClaimAsString("type"))) {
            return Long.valueOf(jwt.getSubject());
        }
        throw new ApiException(HttpStatus.UNAUTHORIZED, "Avval tizimga kiring");
    }
}
