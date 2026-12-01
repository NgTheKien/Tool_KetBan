package com.chinaconnect;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Chạy với MySQL thật trong Docker. Không có Docker → bài này được bỏ qua (không tính là đạt). */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
@TestPropertySource(properties = {
        "app.bootstrap-admin.username=admin",
        "app.bootstrap-admin.password=admin-password-123",
        "spring.jpa.hibernate.ddl-auto=validate"})
class ApiIntegrationTest {
    @Container @ServiceConnection
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.4");

    @Autowired MockMvc mvc;

    @Test
    void apiRequiresLogin() throws Exception {
        mvc.perform(get("/api/dashboard/summary")).andExpect(status().isUnauthorized());
    }

    @Test
    void loginRejectsBadPassword() throws Exception {
        mvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void postWithoutCsrfIsForbidden() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin-password-123\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void accountLifecycle() throws Exception {
        MockHttpSession s = login();
        String body = mvc.perform(post("/api/accounts").session(s).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"displayName\":\"Trang Sale 1\",\"platform\":\"FACEBOOK\",\"browserProfile\":\"Profile 2\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sessionStatus").value("CLOSED"))
                .andReturn().getResponse().getContentAsString();
        String id = body.replaceAll(".*\"id\":(\\d+).*", "$1");

        mvc.perform(post("/api/accounts/" + id + "/session/open").session(s).with(csrf()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.sessionStatus").value("OPEN"));
        mvc.perform(post("/api/accounts/" + id + "/session/pause").session(s).with(csrf()))
                .andExpect(jsonPath("$.sessionStatus").value("PAUSED"));
        mvc.perform(post("/api/accounts/" + id + "/session/resume").session(s).with(csrf()))
                .andExpect(jsonPath("$.sessionStatus").value("OPEN"));
        mvc.perform(post("/api/accounts/" + id + "/check").session(s).with(csrf()))
                .andExpect(jsonPath("$.result").value("NOT_INTEGRATED"));
        mvc.perform(get("/api/accounts?q=sale").session(s))
                .andExpect(jsonPath("$.total").value(1));
        mvc.perform(get("/api/dashboard/summary").session(s))
                .andExpect(jsonPath("$.openSessions").value(1))
                .andExpect(jsonPath("$.leads").doesNotExist());

        // Tạm dừng toàn hệ thống chặn mở phiên mới
        mvc.perform(post("/api/settings/pause").session(s).with(csrf())).andExpect(status().isOk());
        mvc.perform(post("/api/accounts/" + id + "/session/open").session(s).with(csrf()))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("SYSTEM_PAUSED"));
        mvc.perform(post("/api/settings/resume").session(s).with(csrf())).andExpect(status().isOk());

        mvc.perform(delete("/api/accounts/" + id).session(s).with(csrf())).andExpect(status().isNoContent());
    }

    @Test
    void invalidSettingRejected() throws Exception {
        MockHttpSession s = login();
        mvc.perform(patch("/api/settings").session(s).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accounts.max\":\"50\"}"))
                .andExpect(status().isConflict());
    }

    private MockHttpSession login() throws Exception {
        return (MockHttpSession) mvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin-password-123\"}"))
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);
    }
}
