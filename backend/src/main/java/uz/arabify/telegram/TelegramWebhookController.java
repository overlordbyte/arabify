package uz.arabify.telegram;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import uz.arabify.common.Secrets;
import uz.arabify.config.AppProperties;

/** Telegram bot xabarlari shu manzilga keladi. */
@RestController
public class TelegramWebhookController {

    private static final Logger log = LoggerFactory.getLogger(TelegramWebhookController.class);

    private final TelegramBot bot;
    private final String secret;

    public TelegramWebhookController(TelegramBot bot, AppProperties props) {
        this.bot = bot;
        this.secret = props.telegram().webhookSecret();
    }

    @PostMapping("/api/telegram/webhook")
    public ResponseEntity<Void> webhook(
            @RequestHeader(value = "X-Telegram-Bot-Api-Secret-Token", required = false) String header,
            @RequestBody TelegramUpdate update) {
        // So'rov haqiqatan Telegram'dan kelganini tekshiramiz
        if (!Secrets.safeEquals(secret, header)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        try {
            bot.handle(update);
        } catch (Exception e) {
            // Telegram xato javobni qayta-qayta yuboraveradi, shuning uchun baribir 200 qaytaramiz
            log.error("Telegram xabarini qayta ishlashda xato", e);
        }
        return ResponseEntity.ok().build();
    }
}
