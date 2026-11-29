package uz.arabify;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

/** Telegram orqali kirish jarayoni va uning himoyasi. */
class AuthFlowTest extends TestBase {

    private static final String PHONE = "+998 90 123 45 67";
    private static final long TG_ID = 5550001L;

    @Test
    void fullLoginWorksAndTokenOpensApp() throws Exception {
        JsonNode tokens = loginAsUser(PHONE, TG_ID);

        assertThat(tokens.get("user").get("phone").asText()).isEqualTo("998901234567");
        String access = tokens.get("accessToken").asText();
        mvc.perform(get("/api/app/me").header("Authorization", "Bearer " + access))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone").value("998901234567"));
        // Bot avval raqamni so'ragan bo'lishi kerak
        verify(telegram).askForContact(eq(TG_ID), anyString());
    }

    @Test
    void appWithoutTokenIsRejected() throws Exception {
        mvc.perform(get("/api/app/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void contactOfAnotherPersonDoesNotSendCode() throws Exception {
        JsonNode start = postJson("/api/auth/start", "{\"phone\": \"" + PHONE + "\"}", 200);
        String publicId = start.get("botUrl").asText().replaceAll(".*\\?start=", "");
        webhook(startUpdate(TG_ID, publicId)).andExpect(status().isOk());

        // Boshqa odamning kontakti (user_id boshqa) yuborildi
        webhook(contactUpdate(TG_ID, 999L, PHONE)).andExpect(status().isOk());

        verify(telegram, never()).sendText(anyLong(), contains("<code>"));
        assertThat(loginStatus(start.get("loginToken").asText())).isEqualTo("WAITING_CONTACT");
    }

    @Test
    void phoneMismatchDoesNotSendCode() throws Exception {
        JsonNode start = postJson("/api/auth/start", "{\"phone\": \"" + PHONE + "\"}", 200);
        String publicId = start.get("botUrl").asText().replaceAll(".*\\?start=", "");
        webhook(startUpdate(TG_ID, publicId)).andExpect(status().isOk());

        // Telegram akkaunt boshqa raqamga ulangan
        webhook(contactUpdate(TG_ID, TG_ID, "998977777777")).andExpect(status().isOk());

        verify(telegram, never()).sendText(anyLong(), contains("<code>"));
        verify(telegram).sendText(eq(TG_ID), contains("mos kelmadi"));
    }

    @Test
    void webhookWithoutSecretIsRejected() throws Exception {
        mvc.perform(post("/api/telegram/webhook").contentType(MediaType.APPLICATION_JSON).content(startUpdate(1, "x")))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/telegram/webhook").header("X-Telegram-Bot-Api-Secret-Token", "wrong")
                        .contentType(MediaType.APPLICATION_JSON).content(startUpdate(1, "x")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void codeIsLockedAfterFiveWrongAttempts() throws Exception {
        JsonNode start = postJson("/api/auth/start", "{\"phone\": \"" + PHONE + "\"}", 200);
        String loginToken = start.get("loginToken").asText();
        String publicId = start.get("botUrl").asText().replaceAll(".*\\?start=", "");
        webhook(startUpdate(TG_ID, publicId));
        webhook(contactUpdate(TG_ID, TG_ID, PHONE));
        String code = lastSentCode();
        String wrong = code.equals("000000") ? "111111" : "000000";

        for (int i = 0; i < 5; i++) {
            postJson("/api/auth/verify", "{\"loginToken\": \"" + loginToken + "\", \"code\": \"" + wrong + "\"}", 400);
        }
        // To'g'ri kod ham endi ishlamaydi
        postJson("/api/auth/verify", "{\"loginToken\": \"" + loginToken + "\", \"code\": \"" + code + "\"}", 400);
        assertThat(loginStatus(loginToken)).isEqualTo("FAILED");
    }

    @Test
    void expiredCodeIsRejected() throws Exception {
        JsonNode start = postJson("/api/auth/start", "{\"phone\": \"" + PHONE + "\"}", 200);
        String loginToken = start.get("loginToken").asText();
        String publicId = start.get("botUrl").asText().replaceAll(".*\\?start=", "");
        webhook(startUpdate(TG_ID, publicId));
        webhook(contactUpdate(TG_ID, TG_ID, PHONE));
        String code = lastSentCode();

        jdbc.update("UPDATE login_requests SET code_sent_at = now() - interval '6 minutes'");

        JsonNode error = postJson("/api/auth/verify", "{\"loginToken\": \"" + loginToken + "\", \"code\": \"" + code + "\"}", 400);
        assertThat(error.get("error").asText()).contains("muddati");
    }

    @Test
    void codeCannotBeUsedTwice() throws Exception {
        JsonNode start = postJson("/api/auth/start", "{\"phone\": \"" + PHONE + "\"}", 200);
        String loginToken = start.get("loginToken").asText();
        String publicId = start.get("botUrl").asText().replaceAll(".*\\?start=", "");
        webhook(startUpdate(TG_ID, publicId));
        webhook(contactUpdate(TG_ID, TG_ID, PHONE));
        String body = "{\"loginToken\": \"" + loginToken + "\", \"code\": \"" + lastSentCode() + "\"}";

        postJson("/api/auth/verify", body, 200);
        postJson("/api/auth/verify", body, 400);
    }

    @Test
    void tooManyCodesForOnePhoneAreLimited() throws Exception {
        for (int i = 0; i < 3; i++) {
            JsonNode start = postJson("/api/auth/start", "{\"phone\": \"" + PHONE + "\"}", 200);
            String publicId = start.get("botUrl").asText().replaceAll(".*\\?start=", "");
            webhook(startUpdate(TG_ID, publicId));
            webhook(contactUpdate(TG_ID, TG_ID, PHONE));
        }
        postJson("/api/auth/start", "{\"phone\": \"" + PHONE + "\"}", 429);
    }

    @Test
    void strangerCannotBlockLoginByOnlyStartingRequests() throws Exception {
        // Begona odam raqamni ko'p marta kiritdi, lekin kod olmadi: egasi baribir kira oladi
        for (int i = 0; i < 5; i++) {
            postJson("/api/auth/start", "{\"phone\": \"" + PHONE + "\"}", 200);
        }
        loginAsUser(PHONE, TG_ID);
    }

    @Test
    void openingSomeoneElsesLinkDoesNotHijackTheAccount() throws Exception {
        long attacker = 6660001L;
        JsonNode start = postJson("/api/auth/start", "{\"phone\": \"" + PHONE + "\"}", 200);
        String loginToken = start.get("loginToken").asText();
        String publicId = start.get("botUrl").asText().replaceAll(".*\\?start=", "");
        webhook(startUpdate(TG_ID, publicId));
        webhook(contactUpdate(TG_ID, TG_ID, PHONE));
        String code = lastSentCode();

        // Hujumchi havolani qo'lga kiritib, kod yuborilgandan keyin botni ochadi
        webhook(startUpdate(attacker, publicId));
        webhook(contactUpdate(attacker, attacker, "998977777777"));

        postJson("/api/auth/verify", "{\"loginToken\": \"" + loginToken + "\", \"code\": \"" + code + "\"}", 200);
        Long linked = jdbc.queryForObject("SELECT telegram_user_id FROM users WHERE phone = '998901234567'", Long.class);
        assertThat(linked).isEqualTo(TG_ID);

        // Keyingi kirishda hujumchiga kod bormaydi
        org.mockito.Mockito.clearInvocations(telegram);
        JsonNode again = postJson("/api/auth/start", "{\"phone\": \"" + PHONE + "\"}", 200);
        webhook(startUpdate(attacker, again.get("botUrl").asText().replaceAll(".*\\?start=", "")));
        verify(telegram, never()).sendText(eq(attacker), contains("<code>"));
    }

    @Test
    void invalidPhoneIsRejected() throws Exception {
        postJson("/api/auth/start", "{\"phone\": \"12ab\"}", 400);
    }

    @Test
    void returningUserGetsCodeWithoutSharingContactAgain() throws Exception {
        loginAsUser(PHONE, TG_ID);
        org.mockito.Mockito.clearInvocations(telegram);

        JsonNode start = postJson("/api/auth/start", "{\"phone\": \"" + PHONE + "\"}", 200);
        String publicId = start.get("botUrl").asText().replaceAll(".*\\?start=", "");
        webhook(startUpdate(TG_ID, publicId));

        verify(telegram, never()).askForContact(anyLong(), anyString());
        String code = lastSentCode();
        postJson("/api/auth/verify",
                "{\"loginToken\": \"" + start.get("loginToken").asText() + "\", \"code\": \"" + code + "\"}", 200);
    }

    @Test
    void refreshTokenRotatesAndReuseLogsEverythingOut() throws Exception {
        JsonNode tokens = loginAsUser(PHONE, TG_ID);
        String first = tokens.get("refreshToken").asText();

        JsonNode second = postJson("/api/auth/refresh", "{\"refreshToken\": \"" + first + "\"}", 200);
        String secondToken = second.get("refreshToken").asText();
        assertThat(secondToken).isNotEqualTo(first);

        // Eski token qayta ishlatildi -> hamma sessiyalar yopiladi
        postJson("/api/auth/refresh", "{\"refreshToken\": \"" + first + "\"}", 401);
        postJson("/api/auth/refresh", "{\"refreshToken\": \"" + secondToken + "\"}", 401);
    }

    @Test
    void secretsAreStoredOnlyAsHashes() throws Exception {
        JsonNode tokens = loginAsUser(PHONE, TG_ID);
        String refresh = tokens.get("refreshToken").asText();
        Integer plain = jdbc.queryForObject("SELECT count(*) FROM refresh_tokens WHERE token_hash = ?", Integer.class, refresh);
        assertThat(plain).isZero();
    }

    private String loginStatus(String loginToken) throws Exception {
        return postJson("/api/auth/status", "{\"loginToken\": \"" + loginToken + "\"}", 200).get("status").asText();
    }
}
