package com.spiderforms;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthFlowTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void studentCanRegisterAndLogin() throws Exception {
        String rollNumber = "test-" + UUID.randomUUID();
        String password = "test-password-123";

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Test Student",
                                  "rollNumber": "%s",
                                  "password": "%s",
                                  "department": "Computer Science",
                                  "year": 2,
                                  "course": "BSc"
                                }
                                """.formatted(rollNumber, password)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "loginId": "%s",
                                  "password": "%s"
                                }
                                """.formatted(rollNumber, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.loginId").value(rollNumber))
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void loginRejectsIncorrectPassword() throws Exception {
        String rollNumber = "test-" + UUID.randomUUID();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Test Student",
                                  "rollNumber": "%s",
                                  "password": "correct-password",
                                  "department": "Computer Science",
                                  "year": 2,
                                  "course": "BSc"
                                }
                                """.formatted(rollNumber)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "loginId": "%s",
                                  "password": "incorrect-password"
                                }
                                """.formatted(rollNumber)))
                .andExpect(status().isUnauthorized());
    }
}
