package uz.arabify.telegram;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Telegram webhook orqali yuboradigan ma'lumot (faqat bizga kerakli maydonlar).
 * To'liq tavsif: https://core.telegram.org/bots/api#update
 */
public record TelegramUpdate(
        @JsonProperty("update_id") long updateId,
        Message message
) {

    public record Message(
            @JsonProperty("message_id") long messageId,
            From from,
            Chat chat,
            String text,
            Contact contact
    ) {
    }

    public record From(
            long id,
            @JsonProperty("is_bot") boolean isBot,
            @JsonProperty("first_name") String firstName,
            @JsonProperty("last_name") String lastName,
            String username
    ) {
    }

    public record Chat(long id, String type) {
    }

    /** Foydalanuvchi "Raqamni ulashish" tugmasini bosganda keladi. */
    public record Contact(
            @JsonProperty("phone_number") String phoneNumber,
            @JsonProperty("first_name") String firstName,
            @JsonProperty("last_name") String lastName,
            @JsonProperty("user_id") Long userId
    ) {
    }
}
