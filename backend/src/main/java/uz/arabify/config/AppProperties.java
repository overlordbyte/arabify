package uz.arabify.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** application.yml dagi "arabify:" bo'limi. */
@ConfigurationProperties(prefix = "arabify")
public record AppProperties(
        String jwtSecret,
        int accessTokenMinutes,
        int refreshTokenDays,
        int adminTokenHours,
        String adminOrigins,
        String firstAdminUsername,
        String firstAdminPassword,
        Telegram telegram,
        Minio minio
) {
    public record Telegram(
            String botToken,
            String botUsername,
            String webhookSecret,
            String publicUrl,
            String apiUrl
    ) {
    }

    public record Minio(
            String endpoint,
            String publicEndpoint,
            String accessKey,
            String secretKey,
            String bucket
    ) {
    }
}
