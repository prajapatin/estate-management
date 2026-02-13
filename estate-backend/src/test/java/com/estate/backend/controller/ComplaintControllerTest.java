package com.estate.backend.controller;

import com.estate.backend.model.*;
import com.estate.backend.service.ComplaintService;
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

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ComplaintController.class)
class ComplaintControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ComplaintService complaintService;

    @Autowired
    private ObjectMapper objectMapper;

    private User resident;
    private User staffUser;
    private Complaint complaint;

    @BeforeEach
    void setUp() {
        resident = User.builder()
                .id("resident-1")
                .name("Test Resident")
                .email("resident@estate.com")
                .password("password")
                .role(Role.RESIDENT)
                .build();

        staffUser = User.builder()
                .id("staff-1")
                .name("Test Plumber")
                .email("plumber@estate.com")
                .password("password")
                .role(Role.STAFF)
                .build();

        complaint = Complaint.builder()
                .id("complaint-1")
                .title("Leaky Sink")
                .description("Water leaking from kitchen sink")
                .resident(resident)
                .requiredSkill(Skill.PLUMBER)
                .priority(Priority.HIGH)
                .status(ComplaintStatus.OPEN)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("POST /api/complaints")
    class CreateComplaint {

        @Test
        @DisplayName("should create complaint and return 200")
        void shouldCreateComplaint() throws Exception {
            when(complaintService.createComplaint(any(Complaint.class))).thenReturn(complaint);

            mockMvc.perform(post("/api/complaints")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(complaint)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value("complaint-1"))
                    .andExpect(jsonPath("$.title").value("Leaky Sink"))
                    .andExpect(jsonPath("$.status").value("OPEN"));
        }
    }

    @Nested
    @DisplayName("GET /api/complaints")
    class GetAllComplaints {

        @Test
        @DisplayName("should return all complaints")
        void shouldReturnAllComplaints() throws Exception {
            when(complaintService.getAllComplaints()).thenReturn(List.of(complaint));

            mockMvc.perform(get("/api/complaints"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].title").value("Leaky Sink"));
        }

        @Test
        @DisplayName("should return empty list when no complaints")
        void shouldReturnEmptyList() throws Exception {
            when(complaintService.getAllComplaints()).thenReturn(List.of());

            mockMvc.perform(get("/api/complaints"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }
    }

    @Nested
    @DisplayName("PATCH /api/complaints/{id}/status")
    class UpdateStatus {

        @Test
        @DisplayName("should update status and return 200")
        void shouldUpdateStatus() throws Exception {
            doNothing().when(complaintService).updateStatus("complaint-1", ComplaintStatus.RESOLVED);

            mockMvc.perform(patch("/api/complaints/complaint-1/status")
                            .param("status", "RESOLVED"))
                    .andExpect(status().isOk());

            verify(complaintService).updateStatus("complaint-1", ComplaintStatus.RESOLVED);
        }
    }

    @Nested
    @DisplayName("PATCH /api/complaints/{id}/priority")
    class UpdatePriority {

        @Test
        @DisplayName("should update priority and return complaint")
        void shouldUpdatePriority() throws Exception {
            complaint.setPriority(Priority.CRITICAL);
            when(complaintService.prioritizeComplaint("complaint-1", Priority.CRITICAL))
                    .thenReturn(complaint);

            mockMvc.perform(patch("/api/complaints/complaint-1/priority")
                            .param("priority", "CRITICAL"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.priority").value("CRITICAL"));
        }

        @Test
        @DisplayName("should return 404 when complaint not found")
        void shouldReturn404WhenNotFound() throws Exception {
            when(complaintService.prioritizeComplaint("nonexistent", Priority.CRITICAL))
                    .thenReturn(null);

            mockMvc.perform(patch("/api/complaints/nonexistent/priority")
                            .param("priority", "CRITICAL"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("PATCH /api/complaints/{id}/assign")
    class AssignComplaint {

        @Test
        @DisplayName("should assign complaint and return updated complaint")
        void shouldAssignComplaint() throws Exception {
            complaint.setAssignedStaff(staffUser);
            complaint.setStatus(ComplaintStatus.IN_PROGRESS);
            when(complaintService.assignComplaint("complaint-1", "staff-1"))
                    .thenReturn(complaint);

            mockMvc.perform(patch("/api/complaints/complaint-1/assign")
                            .param("staffId", "staff-1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        }

        @Test
        @DisplayName("should return 404 when complaint or staff not found")
        void shouldReturn404WhenNotFound() throws Exception {
            when(complaintService.assignComplaint("nonexistent", "staff-1"))
                    .thenReturn(null);

            mockMvc.perform(patch("/api/complaints/nonexistent/assign")
                            .param("staffId", "staff-1"))
                    .andExpect(status().isNotFound());
        }
    }
}
