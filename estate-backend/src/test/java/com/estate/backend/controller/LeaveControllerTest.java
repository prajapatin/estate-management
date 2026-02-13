package com.estate.backend.controller;

import com.estate.backend.model.LeaveRequest;
import com.estate.backend.model.LeaveStatus;
import com.estate.backend.model.Role;
import com.estate.backend.model.User;
import com.estate.backend.service.LeaveService;
import com.estate.backend.service.UserService;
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

import jakarta.servlet.ServletException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LeaveController.class)
class LeaveControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LeaveService leaveService;

    @MockitoBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    private User staffUser;
    private User manager;
    private LeaveRequest leaveRequest;

    @BeforeEach
    void setUp() {
        staffUser = User.builder()
                .id("staff-1")
                .name("Test Staff")
                .email("staff@estate.com")
                .password("password")
                .role(Role.STAFF)
                .build();

        manager = User.builder()
                .id("manager-1")
                .name("Test Manager")
                .email("manager@estate.com")
                .password("password")
                .role(Role.MANAGER)
                .build();

        leaveRequest = LeaveRequest.builder()
                .id("leave-1")
                .staff(staffUser)
                .startDate(LocalDate.now().plusDays(5))
                .endDate(LocalDate.now().plusDays(6))
                .reason("Family function")
                .status(LeaveStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("POST /api/leaves")
    class RequestLeave {

        @Test
        @DisplayName("should create leave request and return 200")
        void shouldCreateLeaveRequest() throws Exception {
            when(leaveService.requestLeave(any(LeaveRequest.class))).thenReturn(leaveRequest);

            mockMvc.perform(post("/api/leaves")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(leaveRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value("leave-1"))
                    .andExpect(jsonPath("$.reason").value("Family function"))
                    .andExpect(jsonPath("$.status").value("PENDING"));
        }
    }

    @Nested
    @DisplayName("GET /api/leaves/pending")
    class GetPending {

        @Test
        @DisplayName("should return pending leave requests")
        void shouldReturnPendingRequests() throws Exception {
            when(leaveService.getPendingRequests()).thenReturn(List.of(leaveRequest));

            mockMvc.perform(get("/api/leaves/pending"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].status").value("PENDING"));
        }

        @Test
        @DisplayName("should return empty list when no pending requests")
        void shouldReturnEmptyList() throws Exception {
            when(leaveService.getPendingRequests()).thenReturn(List.of());

            mockMvc.perform(get("/api/leaves/pending"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }
    }

    @Nested
    @DisplayName("POST /api/leaves/{id}/approve")
    class ApproveLeave {

        @Test
        @DisplayName("should approve leave request")
        void shouldApproveLeaveRequest() throws Exception {
            leaveRequest.setStatus(LeaveStatus.APPROVED);
            leaveRequest.setApprovedBy(manager);
            when(userService.getUserById("manager-1")).thenReturn(Optional.of(manager));
            when(leaveService.approveLeave("leave-1", manager)).thenReturn(leaveRequest);

            mockMvc.perform(post("/api/leaves/leave-1/approve")
                            .param("managerId", "manager-1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("APPROVED"));
        }

        @Test
        @DisplayName("should throw when manager not found")
        void shouldThrowWhenManagerNotFound() {
            when(userService.getUserById("nonexistent")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> mockMvc.perform(post("/api/leaves/leave-1/approve")
                            .param("managerId", "nonexistent")))
                    .isInstanceOf(ServletException.class)
                    .hasCauseInstanceOf(RuntimeException.class);
        }
    }

    @Nested
    @DisplayName("POST /api/leaves/{id}/reject")
    class RejectLeave {

        @Test
        @DisplayName("should reject leave request")
        void shouldRejectLeaveRequest() throws Exception {
            leaveRequest.setStatus(LeaveStatus.REJECTED);
            leaveRequest.setApprovedBy(manager);
            when(userService.getUserById("manager-1")).thenReturn(Optional.of(manager));
            when(leaveService.rejectLeave("leave-1", manager)).thenReturn(leaveRequest);

            mockMvc.perform(post("/api/leaves/leave-1/reject")
                            .param("managerId", "manager-1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("REJECTED"));
        }

        @Test
        @DisplayName("should throw when manager not found")
        void shouldThrowWhenManagerNotFound() {
            when(userService.getUserById("nonexistent")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> mockMvc.perform(post("/api/leaves/leave-1/reject")
                            .param("managerId", "nonexistent")))
                    .isInstanceOf(ServletException.class)
                    .hasCauseInstanceOf(RuntimeException.class);
        }
    }
}
