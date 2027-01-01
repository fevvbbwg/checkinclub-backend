package com.checkinclub.checkinclub_back.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminAuthorizationIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void anonymousRequestCannotReadAdminCrewMembership() throws Exception {
        mockMvc.perform(get("/api/admin/users/1/crews"))
                .andExpect(status().isUnauthorized());
    }
}
