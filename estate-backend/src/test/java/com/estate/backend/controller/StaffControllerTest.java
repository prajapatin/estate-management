package com.estate.backend.controller;

import com.estate.backend.model.Role;
import com.estate.backend.model.Skill;
import com.estate.backend.model.StaffProfile;
import com.estate.backend.model.User;
import com.estate.backend.service.StaffService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StaffController.class)
class StaffControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StaffService staffService;

    @Autowired
    private ObjectMapper objectMapper;

    private User staffUser;
    private StaffProfile staffProfile;

    @BeforeEach
    void setUp() {
        staffUser = User.builder()
                .id("staff-1")
                .name("Test Plumber")
                .email("plumber@estate.com")
                .password("password")
                .role(Role.STAFF)
                .build();

        staffProfile = StaffProfile.builder()
                .id("profile-1")
                .user(staffUser)
                .skills(Set.of(Skill.PLUMBER))
                .isAvailable(true)
                .build();
    }

    @Nested
    @DisplayName("POST /api/staff")
    class CreateProfile {

        @Test
        @DisplayName("should create staff profile and return it")
        void shouldCreateStaffProfile() throws Exception {
            when(staffService.createStaffProfile(any(StaffProfile.class))).thenReturn(staffProfile);

            mockMvc.perform(post("/api/staff")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(staffProfile)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value("profile-1"));
        }
    }

    @Nested
    @DisplayName("GET /api/staff/skills/{skill}")
    class GetAvailableStaffBySkill {

        @Test
        @DisplayName("should return available staff with matching skill")
        void shouldReturnAvailableStaff() throws Exception {
            when(staffService.findAvailableStaffBySkill(Skill.PLUMBER))
                    .thenReturn(List.of(staffProfile));

            mockMvc.perform(get("/api/staff/skills/PLUMBER"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].id").value("profile-1"));
        }

        @Test
        @DisplayName("should return empty list when no available staff")
        void shouldReturnEmptyList() throws Exception {
            when(staffService.findAvailableStaffBySkill(Skill.ELECTRICIAN))
                    .thenReturn(List.of());

            mockMvc.perform(get("/api/staff/skills/ELECTRICIAN"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }
    }

    @Nested
    @DisplayName("PATCH /api/staff/{id}/availability")
    class UpdateAvailability {

        @Test
        @DisplayName("should update availability and return 200")
        void shouldUpdateAvailability() throws Exception {
            doNothing().when(staffService).updateAvailability("profile-1", false);

            mockMvc.perform(patch("/api/staff/profile-1/availability")
                            .param("available", "false"))
                    .andExpect(status().isOk());

            verify(staffService).updateAvailability("profile-1", false);
        }
    }
}
