package uz.arabify.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import uz.arabify.admin.AdminRepository;
import uz.arabify.auth.TokenService;
import uz.arabify.user.UserRepository;

/**
 * Token hali muddati o'tmagan bo'lsa ham, bloklangan foydalanuvchi yoki
 * o'chirilgan admin darhol kira olmasligi uchun har so'rovda tekshiradi.
 */
@Component
public class AccountStatusFilter extends OncePerRequestFilter {

    private final UserRepository users;
    private final AdminRepository admins;

    public AccountStatusFilter(UserRepository users, AdminRepository admins) {
        this.users = users;
        this.admins = admins;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
            Long id = Long.valueOf(jwt.getSubject());
            String type = jwt.getClaimAsString("type");
            boolean allowed;
            if (TokenService.TYPE_USER.equals(type)) {
                allowed = users.findById(id).map(u -> !u.isBlocked()).orElse(false);
            } else if (TokenService.TYPE_ADMIN.equals(type)) {
                // Rol yoki parol o'zgargan bo'lsa eski token ishlamasin
                String tokenRole = jwt.getClaimAsStringList("roles").get(0);
                Object version = jwt.getClaim("ver");
                int tokenVersion = version instanceof Number n ? n.intValue() : -1;
                allowed = admins.findById(id)
                        .map(a -> a.isActive() && a.getRole().equals(tokenRole) && a.getTokenVersion() == tokenVersion)
                        .orElse(false);
            } else {
                allowed = false;
            }
            if (!allowed) {
                SecurityContextHolder.clearContext();
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"error\":\"Akkaunt bloklangan yoki mavjud emas\"}");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
