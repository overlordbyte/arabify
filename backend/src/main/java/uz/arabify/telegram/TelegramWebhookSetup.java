package uz.arabify.telegram;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import uz.arabify.config.AppProperties;

/** Server ishga tushganda Telegram'ga webhook manzilini ro'yxatdan o'tkazadi. */
@Component
public class TelegramWebhookSetup {

    private static final Logger log = LoggerFactory.getLogger(TelegramWebhookSetup.class);

    private final TelegramClient client;
    private final AppProperties.Telegram config;

    public TelegramWebhookSetup(TelegramClient client, AppProperties props) {
        this.client = client;
        this.config = props.telegram();
        String secret = config.webhookSecret();
        if (secret == null || !secret.matches("[A-Za-z0-9_-]{24,256}") || uz.arabify.config.SecretCheck.isPlaceholder(secret)) {
            throw new IllegalStateException("TELEGRAM_WEBHOOK_SECRET 24-256 belgi bo'lishi kerak (A-Z, a-z, 0-9, _ va -)");
        }
    }

    @EventListener(ApplicationReadyEvent.class)
    public void registerWebhook() {
        if (!client.isConfigured() || config.publicUrl() == null || config.publicUrl().isBlank()) {
            log.info("Telegram webhook o'rnatilmadi (TELEGRAM_BOT_TOKEN yoki PUBLIC_URL bo'sh)");
            return;
        }
        String url = config.publicUrl().replaceAll("/+$", "") + "/api/telegram/webhook";
        try {
            client.setWebhook(url, config.webhookSecret());
            log.info("Telegram webhook o'rnatildi: {}", url);
        } catch (Exception e) {
            log.error("Telegram webhook o'rnatilmadi: {}", e.getMessage());
        }
    }
}
