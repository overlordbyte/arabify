package uz.arabify;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import uz.arabify.config.AppProperties;
import uz.arabify.telegram.TelegramClient;

/** Telegram'ga ketadigan so'rov to'g'ri manzil va shaklda ekanini tekshiradi. */
class TelegramClientTest {

    @Test
    void sendsCodeToCorrectUrlWithTokenUnchanged() {
        AppProperties props = new AppProperties("x".repeat(40), 30, 60, 8, "", "admin", "",
                new AppProperties.Telegram("123456:ABC-def", "bot", "secret_secret_secret_secret", "", "https://api.telegram.org"),
                new AppProperties.Minio("", "", "", "", ""));
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        // Tokendagi ":" o'zgarmasdan qolishi kerak (%3A emas)
        server.expect(requestTo("https://api.telegram.org/bot123456:ABC-def/sendMessage"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.chat_id").value(42))
                .andExpect(jsonPath("$.parse_mode").value("HTML"))
                .andExpect(jsonPath("$.reply_markup.remove_keyboard").value(true))
                .andRespond(withSuccess("{\"ok\":true}", MediaType.APPLICATION_JSON));

        new TelegramClient(props, builder).sendText(42, "salom");
        server.verify();
    }

    @Test
    void contactButtonRequestsContact() {
        AppProperties props = new AppProperties("x".repeat(40), 30, 60, 8, "", "admin", "",
                new AppProperties.Telegram("1:A", "bot", "secret_secret_secret_secret", "", "https://api.telegram.org"),
                new AppProperties.Minio("", "", "", "", ""));
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        server.expect(requestTo("https://api.telegram.org/bot1:A/sendMessage"))
                .andExpect(jsonPath("$.reply_markup.keyboard[0][0].request_contact").value(true))
                .andRespond(withSuccess("{\"ok\":true}", MediaType.APPLICATION_JSON));

        new TelegramClient(props, builder).askForContact(7, "raqam");
        server.verify();
    }
}
