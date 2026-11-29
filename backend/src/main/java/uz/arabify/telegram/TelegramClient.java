package uz.arabify.telegram;

import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import uz.arabify.config.AppProperties;

/** Telegram Bot API ga xabar yuborish. */
@Component
public class TelegramClient {

    private static final Logger log = LoggerFactory.getLogger(TelegramClient.class);

    private final AppProperties.Telegram config;
    private final RestClient http;

    public TelegramClient(AppProperties props, RestClient.Builder builder) {
        this.config = props.telegram();
        this.http = builder.baseUrl(config.apiUrl()).build();
    }

    public boolean isConfigured() {
        return config.botToken() != null && !config.botToken().isBlank();
    }

    /** Oddiy matnli xabar. Agar oldin tugma ko'rsatilgan bo'lsa, uni yashiradi. */
    public void sendText(long chatId, String text) {
        call("sendMessage", Map.of(
                "chat_id", chatId,
                "text", text,
                "parse_mode", "HTML",
                "reply_markup", Map.of("remove_keyboard", true)));
    }

    /** "Raqamni ulashish" tugmasi bilan xabar. */
    public void askForContact(long chatId, String text) {
        Map<String, Object> button = Map.of("text", "📱 Raqamni ulashish", "request_contact", true);
        Map<String, Object> keyboard = Map.of(
                "keyboard", List.of(List.of(button)),
                "resize_keyboard", true,
                "one_time_keyboard", true);
        call("sendMessage", Map.of("chat_id", chatId, "text", text, "parse_mode", "HTML", "reply_markup", keyboard));
    }

    /** Telegram'ga bizning webhook manzilimizni aytadi. */
    public void setWebhook(String url, String secret) {
        call("setWebhook", Map.of(
                "url", url,
                "secret_token", secret,
                "allowed_updates", List.of("message"),
                "drop_pending_updates", true));
    }

    private void call(String method, Map<String, Object> body) {
        if (!isConfigured()) {
            log.warn("TELEGRAM_BOT_TOKEN berilmagan, {} yuborilmadi", method);
            return;
        }
        try {
            http.post()
                    // Token shablon o'zgaruvchisi sifatida berilsa ":" belgisi %3A ga aylanadi, shuning uchun to'g'ridan-to'g'ri qo'shamiz
                    .uri("/bot" + config.botToken() + "/" + method)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            // Xato matnida bot tokeni bo'lishi mumkin, shuning uchun faqat turini yozamiz
            log.error("Telegram {} xato berdi: {}", method, e.getClass().getSimpleName());
            throw new IllegalStateException("Telegram'ga xabar yuborib bo'lmadi");
        }
    }
}
