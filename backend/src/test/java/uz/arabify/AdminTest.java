package uz.arabify;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

/** Admin panel API: kirish, rollar, o'zgarishlar tarixi. */
class AdminTest extends TestBase {

    @Test
    void wrongPasswordFiveTimesLocksAccount() throws Exception {
        for (int i = 0; i < 5; i++) {
            postJson("/api/admin/auth/login", "{\"username\": \"admin\", \"password\": \"wrong-password\"}", 401);
        }
        postJson("/api/admin/auth/login", "{\"username\": \"admin\", \"password\": \"test-admin-password\"}", 429);
    }

    @Test
    void editorCanEditContentButNotUsersOrMoney() throws Exception {
        String admin = "Bearer " + adminToken("admin", "test-admin-password");
        mvc.perform(post("/api/admin/admins").header("Authorization", admin).contentType("application/json")
                        .content("{\"username\": \"muharrir\", \"fullName\": \"M\", \"role\": \"EDITOR\", \"password\": \"editor-password-1\"}"))
                .andExpect(status().isOk());

        String editor = "Bearer " + adminToken("muharrir", "editor-password-1");
        mvc.perform(get("/api/admin/letters").header("Authorization", editor)).andExpect(status().isOk());
        mvc.perform(get("/api/admin/dashboard").header("Authorization", editor)).andExpect(status().isOk());
        mvc.perform(get("/api/admin/users").header("Authorization", editor)).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/purchases").header("Authorization", editor)).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/admins").header("Authorization", editor)).andExpect(status().isForbidden());
    }

    @Test
    void demotedAdminTokenStopsWorking() throws Exception {
        String admin = "Bearer " + adminToken("admin", "test-admin-password");
        String created = mvc.perform(post("/api/admin/admins").header("Authorization", admin).contentType("application/json")
                        .content("{\"username\": \"ikkinchi\", \"role\": \"ADMIN\", \"password\": \"second-admin-pw\"}"))
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(created).get("id").asLong();
        String second = "Bearer " + adminToken("ikkinchi", "second-admin-pw");

        mvc.perform(put("/api/admin/admins/" + id).header("Authorization", admin).contentType("application/json")
                        .content("{\"role\": \"EDITOR\", \"active\": true}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/admin/users").header("Authorization", second)).andExpect(status().isUnauthorized());
    }

    @Test
    void passwordResetKillsOldToken() throws Exception {
        String admin = "Bearer " + adminToken("admin", "test-admin-password");
        String created = mvc.perform(post("/api/admin/admins").header("Authorization", admin).contentType("application/json")
                        .content("{\"username\": \"uchinchi\", \"role\": \"EDITOR\", \"password\": \"third-admin-pw\"}"))
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(created).get("id").asLong();
        String third = "Bearer " + adminToken("uchinchi", "third-admin-pw");

        mvc.perform(post("/api/admin/admins/" + id + "/password").header("Authorization", admin).contentType("application/json")
                        .content("{\"password\": \"new-third-password\"}"))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/admin/letters").header("Authorization", third)).andExpect(status().isUnauthorized());
    }

    @Test
    void editorDoesNotSeeMoney() throws Exception {
        String admin = "Bearer " + adminToken("admin", "test-admin-password");
        mvc.perform(post("/api/admin/admins").header("Authorization", admin).contentType("application/json")
                .content("{\"username\": \"muharrir2\", \"role\": \"EDITOR\", \"password\": \"editor-password-2\"}"));
        String editor = "Bearer " + adminToken("muharrir2", "editor-password-2");
        mvc.perform(get("/api/admin/dashboard").header("Authorization", editor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.revenueTotal").doesNotExist())
                .andExpect(jsonPath("$.users").exists());
        mvc.perform(get("/api/admin/dashboard").header("Authorization", admin))
                .andExpect(jsonPath("$.revenueTotal").exists());
    }

    @Test
    void lastAdminCannotBeDisabled() throws Exception {
        String admin = "Bearer " + adminToken("admin", "test-admin-password");
        long id = jdbc.queryForObject("SELECT id FROM admins WHERE username = 'admin'", Long.class);
        mvc.perform(put("/api/admin/admins/" + id).header("Authorization", admin).contentType("application/json")
                        .content("{\"role\": \"ADMIN\", \"active\": false}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void userTokenCannotOpenAdminApi() throws Exception {
        String user = "Bearer " + loginAsUser("998905556677", 8001).get("accessToken").asText();
        mvc.perform(get("/api/admin/dashboard").header("Authorization", user)).andExpect(status().isForbidden());
    }

    @Test
    void wordCrudIsAudited() throws Exception {
        String admin = "Bearer " + adminToken("admin", "test-admin-password");
        mvc.perform(post("/api/admin/words").header("Authorization", admin).contentType("application/json")
                        .content("{\"arabic\": \"قِطّ\", \"transliteration\": \"qiṭṭ\", \"meaning\": \"mushuk\", \"category\": \"uy\"}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/admin/audit").header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].action").value("CREATE_WORD"));
    }

    @Test
    void uploadUrlRejectsWrongFileType() throws Exception {
        String admin = "Bearer " + adminToken("admin", "test-admin-password");
        mvc.perform(post("/api/admin/files/upload-url").header("Authorization", admin).contentType("application/json")
                        .content("{\"folder\": \"videos\", \"fileName\": \"x.exe\", \"contentType\": \"application/x-msdownload\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/admin/files/upload-url").header("Authorization", admin).contentType("application/json")
                        .content("{\"folder\": \"videos\", \"fileName\": \"Dars 1.mp4\", \"contentType\": \"video/mp4\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.objectKey").value(org.hamcrest.Matchers.startsWith("videos/")));
    }
}
