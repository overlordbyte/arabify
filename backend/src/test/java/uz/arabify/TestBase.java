package uz.arabify;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import uz.arabify.telegram.TelegramClient;

/** Barcha testlar uchun umumiy: haqiqiy PostgreSQL, soxta Telegram, tayyor yordamchi metodlar. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class TestBase {

    protected static final String WEBHOOK_SECRET = "test_webhook_secret_1234567890";

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected ObjectMapper json;

    @Autowired
    protected JdbcTemplate jdbc;

    @MockitoBean
    protected TelegramClient telegram;

    @BeforeEach
    void cleanDatabase() {
        jdbc.execute("TRUNCATE users, login_requests, refresh_tokens, purchases, lesson_progress, admin_audit_log RESTART IDENTITY CASCADE");
        jdbc.execute("DELETE FROM admins WHERE username <> 'admin'");
        jdbc.execute("UPDATE admins SET failed_attempts = 0, locked_until = NULL, active = TRUE, role = 'ADMIN'");
        Mockito.reset(telegram);
        Mockito.when(telegram.isConfigured()).thenReturn(true);
    }

    protected JsonNode postJson(String url, String body, int expectedStatus) throws Exception {
        String response = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().is(expectedStatus))
                .andReturn().getResponse().getContentAsString();
        return response.isEmpty() ? null : json.readTree(response);
    }

    protected ResultActions webhook(String updateJson) throws Exception {
        return mvc.perform(post("/api/telegram/webhook")
                .header("X-Telegram-Bot-Api-Secret-Token", WEBHOOK_SECRET)
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateJson));
    }

    protected String startUpdate(long telegramUserId, String startParam) {
        return """
                {"update_id": 1, "message": {"message_id": 1,
                  "from": {"id": %d, "is_bot": false, "first_name": "Ali"},
                  "chat": {"id": %d, "type": "private"},
                  "text": "/start %s"}}
                """.formatted(telegramUserId, telegramUserId, startParam);
    }

    protected String contactUpdate(long fromId, long contactUserId, String phone) {
        return """
                {"update_id": 2, "message": {"message_id": 2,
                  "from": {"id": %d, "is_bot": false, "first_name": "Ali"},
                  "chat": {"id": %d, "type": "private"},
                  "contact": {"phone_number": "%s", "first_name": "Ali", "user_id": %d}}}
                """.formatted(fromId, fromId, phone, contactUserId);
    }

    /** Soxta Telegram'ga yuborilgan oxirgi 6 xonali kodni oladi. */
    protected String lastSentCode() {
        ArgumentCaptor<String> text = ArgumentCaptor.forClass(String.class);
        verify(telegram, atLeastOnce()).sendText(anyLong(), text.capture());
        List<String> all = text.getAllValues();
        for (int i = all.size() - 1; i >= 0; i--) {
            Matcher m = Pattern.compile("<code>(\\d{6})</code>").matcher(all.get(i));
            if (m.find()) {
                return m.group(1);
            }
        }
        throw new AssertionError("Kod yuborilmagan");
    }

    /** To'liq kirish jarayoni: ilova -> bot -> kontakt -> kod -> tokenlar. */
    protected JsonNode loginAsUser(String phone, long telegramUserId) throws Exception {
        JsonNode start = postJson("/api/auth/start", "{\"phone\": \"" + phone + "\"}", 200);
        String loginToken = start.get("loginToken").asText();
        String publicId = start.get("botUrl").asText().replaceAll(".*\\?start=", "");
        webhook(startUpdate(telegramUserId, publicId)).andExpect(status().isOk());
        webhook(contactUpdate(telegramUserId, telegramUserId, phone)).andExpect(status().isOk());
        String code = lastSentCode();
        return postJson("/api/auth/verify", "{\"loginToken\": \"" + loginToken + "\", \"code\": \"" + code + "\"}", 200);
    }

    protected String adminToken(String username, String password) throws Exception {
        JsonNode res = postJson("/api/admin/auth/login",
                "{\"username\": \"" + username + "\", \"password\": \"" + password + "\"}", 200);
        return res.get("token").asText();
    }
}
