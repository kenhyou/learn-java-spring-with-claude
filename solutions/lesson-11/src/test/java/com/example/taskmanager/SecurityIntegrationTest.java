package com.example.taskmanager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies the authorization rules with the real in-memory users (reader/admin).
 */
@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void noCredentials_isUnauthorized() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void reader_canReadTasks() throws Exception {
        mockMvc.perform(get("/api/tasks").with(httpBasic("reader", "reader-pass")))
                .andExpect(status().isOk());
    }

    @Test
    void reader_cannotDelete_isForbidden() throws Exception {
        mockMvc.perform(delete("/api/tasks/1").with(httpBasic("reader", "reader-pass")))
                .andExpect(status().isForbidden());
    }

    @Test
    void admin_canDelete() throws Exception {
        // 404 (no such task) proves we got PAST authorization — not 401/403.
        mockMvc.perform(delete("/api/tasks/999999").with(httpBasic("admin", "admin-pass")))
                .andExpect(status().isNotFound());
    }

    @Test
    void publicHealthCheck_isOpen() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk());
    }
}
