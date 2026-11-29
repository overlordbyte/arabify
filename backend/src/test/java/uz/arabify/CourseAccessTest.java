package uz.arabify;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Pullik kurs videolari faqat to'lovdan keyin ochiladi. */
class CourseAccessTest extends TestBase {

    private long paidCourseId;
    private long paidLessonId;
    private long previewLessonId;

    @BeforeEach
    void prepareCourse() {
        paidCourseId = jdbc.queryForObject("SELECT id FROM courses WHERE price > 0 ORDER BY id LIMIT 1", Long.class);
        previewLessonId = jdbc.queryForObject("SELECT id FROM lessons WHERE course_id = ? AND free_preview ORDER BY id LIMIT 1", Long.class, paidCourseId);
        paidLessonId = jdbc.queryForObject("SELECT id FROM lessons WHERE course_id = ? AND NOT free_preview ORDER BY id LIMIT 1", Long.class, paidCourseId);
        jdbc.update("UPDATE lessons SET video_key = 'videos/test/' || id || '.mp4' WHERE course_id = ?", paidCourseId);
    }

    @Test
    void catalogIsPublic() throws Exception {
        mvc.perform(get("/api/catalog/letters")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(28));
        mvc.perform(get("/api/catalog/courses")).andExpect(status().isOk());
        mvc.perform(get("/api/catalog/words?q=kitob")).andExpect(status().isOk()).andExpect(jsonPath("$.items[0].arabic").value("كِتَاب"));
    }

    @Test
    void paidLessonIsLockedUntilAdminConfirmsPayment() throws Exception {
        String user = "Bearer " + loginAsUser("998901112233", 7001).get("accessToken").asText();

        mvc.perform(get("/api/app/lessons/" + paidLessonId + "/video").header("Authorization", user))
                .andExpect(status().isForbidden());
        // Bepul namunaviy dars ochiq
        mvc.perform(get("/api/app/lessons/" + previewLessonId + "/video").header("Authorization", user))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value(org.hamcrest.Matchers.startsWith("http://files.test/arabify-test/videos/test/")));

        // Sotib olish: PENDING
        String purchase = mvc.perform(post("/api/app/courses/" + paidCourseId + "/purchase").header("Authorization", user))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn().getResponse().getContentAsString();
        long purchaseId = json.readTree(purchase).get("id").asLong();
        mvc.perform(get("/api/app/lessons/" + paidLessonId + "/video").header("Authorization", user))
                .andExpect(status().isForbidden());

        // Admin to'lovni tasdiqlaydi
        String admin = "Bearer " + adminToken("admin", "test-admin-password");
        mvc.perform(post("/api/admin/purchases/" + purchaseId + "/confirm").header("Authorization", admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PAID"));

        mvc.perform(get("/api/app/lessons/" + paidLessonId + "/video").header("Authorization", user))
                .andExpect(status().isOk());
        mvc.perform(get("/api/app/courses/" + paidCourseId).header("Authorization", user))
                .andExpect(status().isOk()).andExpect(jsonPath("$.hasAccess").value(true));
    }

    @Test
    void purchasingTwiceReturnsSamePurchase() throws Exception {
        String user = "Bearer " + loginAsUser("998901112244", 7002).get("accessToken").asText();
        String a = mvc.perform(post("/api/app/courses/" + paidCourseId + "/purchase").header("Authorization", user))
                .andReturn().getResponse().getContentAsString();
        String b = mvc.perform(post("/api/app/courses/" + paidCourseId + "/purchase").header("Authorization", user))
                .andReturn().getResponse().getContentAsString();
        assertThat(json.readTree(a).get("id")).isEqualTo(json.readTree(b).get("id"));
    }

    @Test
    void blockedUserLosesAccessImmediately() throws Exception {
        JsonNode tokens = loginAsUser("998901112255", 7003);
        String user = "Bearer " + tokens.get("accessToken").asText();
        long userId = tokens.get("user").get("id").asLong();

        String admin = "Bearer " + adminToken("admin", "test-admin-password");
        mvc.perform(post("/api/admin/users/" + userId + "/block").header("Authorization", admin)
                        .contentType("application/json").content("{\"blocked\": true}"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/app/me").header("Authorization", user)).andExpect(status().isUnauthorized());
        postJson("/api/auth/refresh", "{\"refreshToken\": \"" + tokens.get("refreshToken").asText() + "\"}", 401);
    }
}
