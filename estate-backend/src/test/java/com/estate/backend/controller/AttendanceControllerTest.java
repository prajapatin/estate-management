package com.estate.backend.controller;

import com.estate.backend.model.Attendance;
import com.estate.backend.model.AttendanceStatus;
import com.estate.backend.model.Role;
import com.estate.backend.model.User;
import com.estate.backend.service.AttendanceService;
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
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AttendanceController.class)
class AttendanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AttendanceService attendanceService;

    @MockitoBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    private User staffUser;
    private Attendance attendance;

    @BeforeEach
    void setUp() {
        staffUser = User.builder()
                .id("staff-1")
                .name("Test Staff")
                .email("staff@estate.com")
                .password("password")
                .role(Role.STAFF)
                .build();

        attendance = Attendance.builder()
                .id("attendance-1")
                .staff(staffUser)
                .date(LocalDate.now())
                .status(AttendanceStatus.PRESENT)
                .build();
    }

    @Nested
    @DisplayName("POST /api/attendance")
    class MarkAttendance {

        @Test
        @DisplayName("should mark attendance and return 200")
        void shouldMarkAttendance() throws Exception {
            when(userService.getUserById("staff-1")).thenReturn(Optional.of(staffUser));
            when(attendanceService.markAttendance(eq(staffUser), eq(AttendanceStatus.PRESENT)))
                    .thenReturn(attendance);

            mockMvc.perform(post("/api/attendance")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    Map.of("staffId", "staff-1", "status", "PRESENT"))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value("attendance-1"))
                    .andExpect(jsonPath("$.status").value("PRESENT"));
        }

        @Test
        @DisplayName("should throw when staff not found")
        void shouldThrowWhenStaffNotFound() {
            when(userService.getUserById("nonexistent")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> mockMvc.perform(post("/api/attendance")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    Map.of("staffId", "nonexistent", "status", "PRESENT")))))
                    .isInstanceOf(ServletException.class)
                    .hasCauseInstanceOf(RuntimeException.class);
        }
    }

    @Nested
    @DisplayName("GET /api/attendance/{staffId}")
    class GetHistory {

        @Test
        @DisplayName("should return attendance history for staff")
        void shouldReturnAttendanceHistory() throws Exception {
            when(userService.getUserById("staff-1")).thenReturn(Optional.of(staffUser));
            when(attendanceService.getAttendanceHistory(staffUser)).thenReturn(List.of(attendance));

            mockMvc.perform(get("/api/attendance/staff-1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].status").value("PRESENT"));
        }

        @Test
        @DisplayName("should throw when staff not found")
        void shouldThrowWhenStaffNotFound() {
            when(userService.getUserById("nonexistent")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> mockMvc.perform(get("/api/attendance/nonexistent")))
                    .isInstanceOf(ServletException.class)
                    .hasCauseInstanceOf(RuntimeException.class);
        }

        @Test
        @DisplayName("should return empty list when no attendance records")
        void shouldReturnEmptyList() throws Exception {
            when(userService.getUserById("staff-1")).thenReturn(Optional.of(staffUser));
            when(attendanceService.getAttendanceHistory(staffUser)).thenReturn(List.of());

            mockMvc.perform(get("/api/attendance/staff-1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }
    }
}
