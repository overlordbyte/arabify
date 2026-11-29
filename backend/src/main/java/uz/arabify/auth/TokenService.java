package uz.arabify.auth;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import uz.arabify.config.AppProperties;

/**
 * Qisqa muddatli access token (JWT) yaratadi.
 * Tokenda: sub = id, type = "user" yoki "admin", roles = ["USER"] / ["ADMIN"] / ["EDITOR"].
 */
@Service
public class TokenService {

    public static final String TYPE_USER = "user";
    public static final String TYPE_ADMIN = "admin";

    private final JwtEncoder encoder;
    private final AppProperties props;

    public TokenService(JwtEncoder encoder, AppProperties props) {
        this.encoder = encoder;
        this.props = props;
    }

    public String userAccessToken(Long userId) {
        Instant expiresAt = Instant.now().plus(props.accessTokenMinutes(), ChronoUnit.MINUTES);
        return create(userId, TYPE_USER, "USER", expiresAt, 0);
    }

    public String adminAccessToken(Long adminId, String role, int tokenVersion) {
        Instant expiresAt = Instant.now().plus(props.adminTokenHours(), ChronoUnit.HOURS);
        return create(adminId, TYPE_ADMIN, role, expiresAt, tokenVersion);
    }

    public long accessTokenSeconds() {
        return props.accessTokenMinutes() * 60L;
    }

    private String create(Long id, String type, String role, Instant expiresAt, int version) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("arabify")
                .subject(String.valueOf(id))
                .issuedAt(Instant.now())
                .expiresAt(expiresAt)
                .claim("type", type)
                .claim("roles", List.of(role))
                .claim("ver", version)
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
