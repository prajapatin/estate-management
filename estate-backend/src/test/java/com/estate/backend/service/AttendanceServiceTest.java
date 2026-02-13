package com.estate.backend.service;

import com.estate.backend.model.Attendance;
import com.estate.backend.model.AttendanceStatus;
import com.estate.backend.model.Role;
import com.estate.backend.model.User;
import com.estate.backend.repository.AttendanceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private StaffService staffService;

    @InjectMocks
    private AttendanceService attendanceService;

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
    @DisplayName("markAttendance")
    class MarkAttendance {

        @Test
        @DisplayName("should create new attendance record when none exists for today")
        void shouldCreateNewAttendanceRecord() {
            when(attendanceRepository.findByStaffAndDate(eq(staffUser), any(LocalDate.class)))
                    .thenReturn(Optional.empty());
            when(attendanceRepository.save(any(Attendance.class))).thenAnswer(inv -> inv.getArgument(0));

            Attendance result = attendanceService.markAttendance(staffUser, AttendanceStatus.PRESENT);

            assertThat(result).isNotNull();
            assertThat(result.getStaff()).isEqualTo(staffUser);
            assertThat(result.getStatus()).isEqualTo(AttendanceStatus.PRESENT);
            assertThat(result.getDate()).isEqualTo(LocalDate.now());
            verify(staffService).updateAvailability("staff-1", true);
        }

        @Test
        @DisplayName("should update existing attendance record for today")
        void shouldUpdateExistingAttendanceRecord() {
            when(attendanceRepository.findByStaffAndDate(eq(staffUser), any(LocalDate.class)))
                    .thenReturn(Optional.of(attendance));
            when(attendanceRepository.save(any(Attendance.class))).thenAnswer(inv -> inv.getArgument(0));

            Attendance result = attendanceService.markAttendance(staffUser, AttendanceStatus.ABSENT);

            assertThat(result.getStatus()).isEqualTo(AttendanceStatus.ABSENT);
            assertThat(result.getId()).isEqualTo("attendance-1");
            verify(staffService).updateAvailability("staff-1", false);
        }

        @Test
        @DisplayName("should mark staff as available when status is PRESENT")
        void shouldMarkAvailableWhenPresent() {
            when(attendanceRepository.findByStaffAndDate(eq(staffUser), any(LocalDate.class)))
                    .thenReturn(Optional.empty());
            when(attendanceRepository.save(any(Attendance.class))).thenAnswer(inv -> inv.getArgument(0));

            attendanceService.markAttendance(staffUser, AttendanceStatus.PRESENT);

            verify(staffService).updateAvailability("staff-1", true);
        }

        @Test
        @DisplayName("should mark staff as unavailable when status is ABSENT")
        void shouldMarkUnavailableWhenAbsent() {
            when(attendanceRepository.findByStaffAndDate(eq(staffUser), any(LocalDate.class)))
                    .thenReturn(Optional.empty());
            when(attendanceRepository.save(any(Attendance.class))).thenAnswer(inv -> inv.getArgument(0));

            attendanceService.markAttendance(staffUser, AttendanceStatus.ABSENT);

            verify(staffService).updateAvailability("staff-1", false);
        }

        @Test
        @DisplayName("should mark staff as unavailable when status is LEAVE")
        void shouldMarkUnavailableWhenLeave() {
            when(attendanceRepository.findByStaffAndDate(eq(staffUser), any(LocalDate.class)))
                    .thenReturn(Optional.empty());
            when(attendanceRepository.save(any(Attendance.class))).thenAnswer(inv -> inv.getArgument(0));

            attendanceService.markAttendance(staffUser, AttendanceStatus.LEAVE);

            verify(staffService).updateAvailability("staff-1", false);
        }
    }

    @Nested
    @DisplayName("getAttendanceHistory")
    class GetAttendanceHistory {

        @Test
        @DisplayName("should return attendance history for staff")
        void shouldReturnAttendanceHistory() {
            when(attendanceRepository.findByStaff(staffUser)).thenReturn(List.of(attendance));

            List<Attendance> result = attendanceService.getAttendanceHistory(staffUser);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getStaff()).isEqualTo(staffUser);
        }

        @Test
        @DisplayName("should return empty list when no attendance records")
        void shouldReturnEmptyList() {
            when(attendanceRepository.findByStaff(staffUser)).thenReturn(List.of());

            List<Attendance> result = attendanceService.getAttendanceHistory(staffUser);

            assertThat(result).isEmpty();
        }
    }
}
