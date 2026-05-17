package com.appointment.controller;

import com.appointment.dto.AuthRequest;
import com.appointment.dto.SlotRequest;
import com.appointment.entity.Role;
import com.appointment.entity.User;
import com.appointment.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AppointmentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testUnauthorizedAccess() throws Exception {
        // Try accessing secured endpoint without JWT
        mockMvc.perform(get("/appointments/user"))
                .andExpect(status().isForbidden());
    }

    @Test
    void testAdminAccessToUserEndpoint() throws Exception {
        // Register an Admin
        User admin = new User("Admin", "admin.test@example.com", passwordEncoder.encode("admin"), Role.ADMIN);
        userRepository.save(admin);

        // Login to get token
        AuthRequest loginRequest = new AuthRequest("admin.test@example.com", "admin");
        String res = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String token = objectMapper.readTree(res).get("token").asText();

        // Admin trying to create a slot (Allowed)
        SlotRequest slotReq = new SlotRequest();
        slotReq.setStartTime(LocalDateTime.now().plusDays(2));
        slotReq.setEndTime(LocalDateTime.now().plusDays(2).plusHours(1));

        mockMvc.perform(post("/admin/slots")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(slotReq)))
                .andExpect(status().isCreated());
    }
}
