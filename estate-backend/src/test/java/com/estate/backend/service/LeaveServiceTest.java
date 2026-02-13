package com.estate.backend.service;

import com.estate.backend.model.LeaveRequest;
import com.estate.backend.model.LeaveStatus;
import com.estate.backend.model.Role;
import com.estate.backend.model.User;
import com.estate.backend.repository.LeaveRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaveServiceTest {

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    @InjectMocks
    private LeaveService leaveService;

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
    @DisplayName("requestLeave")
    class RequestLeave {

        @Test
        @DisplayName("should set status to PENDING and save")
        void shouldSetPendingAndSave() {
            leaveRequest.setStatus(null);
            when(leaveRequestRepository.save(any(LeaveRequest.class))).thenAnswer(inv -> inv.getArgument(0));

            LeaveRequest result = leaveService.requestLeave(leaveRequest);

            assertThat(result.getStatus()).isEqualTo(LeaveStatus.PENDING);
            verify(leaveRequestRepository).save(leaveRequest);
        }
    }

    @Nested
    @DisplayName("getLeaveRequestsByStaff")
    class GetLeaveRequestsByStaff {

        @Test
        @DisplayName("should return leave requests for a staff member")
        void shouldReturnLeaveRequestsForStaff() {
            when(leaveRequestRepository.findByStaff(staffUser)).thenReturn(List.of(leaveRequest));

            List<LeaveRequest> result = leaveService.getLeaveRequestsByStaff(staffUser);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getStaff()).isEqualTo(staffUser);
        }

        @Test
        @DisplayName("should return empty list when no leave requests")
        void shouldReturnEmptyList() {
            when(leaveRequestRepository.findByStaff(staffUser)).thenReturn(List.of());

            List<LeaveRequest> result = leaveService.getLeaveRequestsByStaff(staffUser);

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("getPendingRequests")
    class GetPendingRequests {

        @Test
        @DisplayName("should return only pending leave requests")
        void shouldReturnPendingRequests() {
            when(leaveRequestRepository.findByStatus(LeaveStatus.PENDING))
                    .thenReturn(List.of(leaveRequest));

            List<LeaveRequest> result = leaveService.getPendingRequests();

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getStatus()).isEqualTo(LeaveStatus.PENDING);
        }
    }

    @Nested
    @DisplayName("approveLeave")
    class ApproveLeave {

        @Test
        @DisplayName("should approve leave request and set manager")
        void shouldApproveLeaveRequest() {
            when(leaveRequestRepository.findById("leave-1")).thenReturn(Optional.of(leaveRequest));
            when(leaveRequestRepository.save(any(LeaveRequest.class))).thenAnswer(inv -> inv.getArgument(0));

            LeaveRequest result = leaveService.approveLeave("leave-1", manager);

            assertThat(result.getStatus()).isEqualTo(LeaveStatus.APPROVED);
            assertThat(result.getApprovedBy()).isEqualTo(manager);
        }

        @Test
        @DisplayName("should throw RuntimeException when leave request not found")
        void shouldThrowWhenNotFound() {
            when(leaveRequestRepository.findById("nonexistent")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> leaveService.approveLeave("nonexistent", manager))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Leave request not found");
        }
    }

    @Nested
    @DisplayName("rejectLeave")
    class RejectLeave {

        @Test
        @DisplayName("should reject leave request and set manager")
        void shouldRejectLeaveRequest() {
            when(leaveRequestRepository.findById("leave-1")).thenReturn(Optional.of(leaveRequest));
            when(leaveRequestRepository.save(any(LeaveRequest.class))).thenAnswer(inv -> inv.getArgument(0));

            LeaveRequest result = leaveService.rejectLeave("leave-1", manager);

            assertThat(result.getStatus()).isEqualTo(LeaveStatus.REJECTED);
            assertThat(result.getApprovedBy()).isEqualTo(manager);
        }

        @Test
        @DisplayName("should throw RuntimeException when leave request not found")
        void shouldThrowWhenNotFound() {
            when(leaveRequestRepository.findById("nonexistent")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> leaveService.rejectLeave("nonexistent", manager))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Leave request not found");
        }
    }
}
