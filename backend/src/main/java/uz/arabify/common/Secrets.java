package uz.arabify.common;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Component;
import uz.arabify.config.AppProperties;

/**
 * Tasodifiy tokenlar va kodlar yaratish hamda ularni hash qilish.
 * Bazada token va kodlarning o'zi emas, faqat HMAC-SHA256 hashi saqlanadi.
 */
@Component
public class Secrets {

    private final SecureRandom random = new SecureRandom();
    private final SecretKeySpec hmacKey;

    public Secrets(AppProperties props) {
        this.hmacKey = new SecretKeySpec(("hash:" + props.jwtSecret()).getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    /** URL'da ishlatsa bo'ladigan tasodifiy matn. 32 bayt = 43 belgi. */
    public String randomToken(int bytes) {
        byte[] buffer = new byte[bytes];
        random.nextBytes(buffer);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(buffer);
    }

    /** 6 xonali raqamli kod, masalan "048213". */
    public String randomCode() {
        int number = random.nextInt(1_000_000);
        return String.format("%06d", number);
    }

    public String hash(String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(hmacKey);
            byte[] result = mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(result);
        } catch (Exception e) {
            throw new IllegalStateException("HMAC ishlamadi", e);
        }
    }

    /** Ikki matnni vaqt bo'yicha teng tezlikda solishtiradi (timing hujumidan himoya). */
    public static boolean safeEquals(String a, String b) {
        if (a == null || b == null) {
            return false;
        }
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }
}
