package com.estate.backend.service;

import com.estate.backend.model.*;
import com.estate.backend.repository.ComplaintRepository;
import com.estate.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ComplaintServiceTest {

    @Mock
    private ComplaintRepository complaintRepository;

    @Mock
    private StaffService staffService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ComplaintService complaintService;

    private User resident;
    private User staffUser;
    private StaffProfile staffProfile;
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

        staffProfile = StaffProfile.builder()
                .id("profile-1")
                .user(staffUser)
                .skills(java.util.Set.of(Skill.PLUMBER))
                .isAvailable(true)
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
    @DisplayName("createComplaint")
    class CreateComplaint {

        @Test
        @DisplayName("should create complaint and auto-assign staff when available")
        void shouldCreateAndAutoAssignStaff() {
            when(staffService.findAvailableStaffBySkill(Skill.PLUMBER))
                    .thenReturn(List.of(staffProfile));
            when(complaintRepository.save(any(Complaint.class))).thenAnswer(inv -> inv.getArgument(0));

            Complaint result = complaintService.createComplaint(complaint);

            assertThat(result.getStatus()).isEqualTo(ComplaintStatus.IN_PROGRESS);
            assertThat(result.getAssignedStaff()).isEqualTo(staffUser);
            verify(staffService).findAvailableStaffBySkill(Skill.PLUMBER);
            verify(complaintRepository).save(any(Complaint.class));
        }

        @Test
        @DisplayName("should create complaint with OPEN status when no staff available")
        void shouldCreateWithOpenStatusWhenNoStaffAvailable() {
            when(staffService.findAvailableStaffBySkill(Skill.PLUMBER))
                    .thenReturn(List.of());
            when(complaintRepository.save(any(Complaint.class))).thenAnswer(inv -> inv.getArgument(0));

            Complaint result = complaintService.createComplaint(complaint);

            assertThat(result.getStatus()).isEqualTo(ComplaintStatus.OPEN);
            assertThat(result.getAssignedStaff()).isNull();
        }

        @Test
        @DisplayName("should create complaint with OPEN status when no skill required")
        void shouldCreateWithOpenStatusWhenNoSkillRequired() {
            complaint.setRequiredSkill(null);
            when(complaintRepository.save(any(Complaint.class))).thenAnswer(inv -> inv.getArgument(0));

            Complaint result = complaintService.createComplaint(complaint);

            assertThat(result.getStatus()).isEqualTo(ComplaintStatus.OPEN);
            verify(staffService, never()).findAvailableStaffBySkill(any());
        }
    }

    @Nested
    @DisplayName("getAllComplaints")
    class GetAllComplaints {

        @Test
        @DisplayName("should return all complaints")
        void shouldReturnAllComplaints() {
            when(complaintRepository.findAll()).thenReturn(List.of(complaint));

            List<Complaint> result = complaintService.getAllComplaints();

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getTitle()).isEqualTo("Leaky Sink");
        }

        @Test
        @DisplayName("should return empty list when no complaints")
        void shouldReturnEmptyList() {
            when(complaintRepository.findAll()).thenReturn(List.of());

            List<Complaint> result = complaintService.getAllComplaints();

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("getComplaintsByResident")
    class GetComplaintsByResident {

        @Test
        @DisplayName("should return complaints for a specific resident")
        void shouldReturnComplaintsForResident() {
            when(complaintRepository.findByResident(resident)).thenReturn(List.of(complaint));

            List<Complaint> result = complaintService.getComplaintsByResident(resident);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getResident()).isEqualTo(resident);
        }
    }

    @Nested
    @DisplayName("getComplaintsByStaff")
    class GetComplaintsByStaff {

        @Test
        @DisplayName("should return complaints assigned to a staff member")
        void shouldReturnComplaintsForStaff() {
            complaint.setAssignedStaff(staffUser);
            when(complaintRepository.findByAssignedStaff(staffUser)).thenReturn(List.of(complaint));

            List<Complaint> result = complaintService.getComplaintsByStaff(staffUser);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getAssignedStaff()).isEqualTo(staffUser);
        }
    }

    @Nested
    @DisplayName("updateStatus")
    class UpdateStatus {

        @Test
        @DisplayName("should update status when complaint exists")
        void shouldUpdateStatusWhenExists() {
            when(complaintRepository.findById("complaint-1")).thenReturn(Optional.of(complaint));
            when(complaintRepository.save(any(Complaint.class))).thenAnswer(inv -> inv.getArgument(0));

            complaintService.updateStatus("complaint-1", ComplaintStatus.RESOLVED);

            verify(complaintRepository).save(argThat(c -> c.getStatus() == ComplaintStatus.RESOLVED));
        }

        @Test
        @DisplayName("should do nothing when complaint not found")
        void shouldDoNothingWhenNotFound() {
            when(complaintRepository.findById("nonexistent")).thenReturn(Optional.empty());

            complaintService.updateStatus("nonexistent", ComplaintStatus.RESOLVED);

            verify(complaintRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("prioritizeComplaint")
    class PrioritizeComplaint {

        @Test
        @DisplayName("should update priority when complaint exists")
        void shouldUpdatePriorityWhenExists() {
            when(complaintRepository.findById("complaint-1")).thenReturn(Optional.of(complaint));
            when(complaintRepository.save(any(Complaint.class))).thenAnswer(inv -> inv.getArgument(0));

            Complaint result = complaintService.prioritizeComplaint("complaint-1", Priority.CRITICAL);

            assertThat(result).isNotNull();
            assertThat(result.getPriority()).isEqualTo(Priority.CRITICAL);
        }

        @Test
        @DisplayName("should return null when complaint not found")
        void shouldReturnNullWhenNotFound() {
            when(complaintRepository.findById("nonexistent")).thenReturn(Optional.empty());

            Complaint result = complaintService.prioritizeComplaint("nonexistent", Priority.CRITICAL);

            assertThat(result).isNull();
        }
    }

    @Nested
    @DisplayName("assignComplaint")
    class AssignComplaint {

        @Test
        @DisplayName("should assign staff to complaint when both exist")
        void shouldAssignStaffWhenBothExist() {
            when(complaintRepository.findById("complaint-1")).thenReturn(Optional.of(complaint));
            when(userRepository.findById("staff-1")).thenReturn(Optional.of(staffUser));
            when(complaintRepository.save(any(Complaint.class))).thenAnswer(inv -> inv.getArgument(0));

            Complaint result = complaintService.assignComplaint("complaint-1", "staff-1");

            assertThat(result).isNotNull();
            assertThat(result.getAssignedStaff()).isEqualTo(staffUser);
            assertThat(result.getStatus()).isEqualTo(ComplaintStatus.IN_PROGRESS);
        }

        @Test
        @DisplayName("should return null when complaint not found")
        void shouldReturnNullWhenComplaintNotFound() {
            when(complaintRepository.findById("nonexistent")).thenReturn(Optional.empty());
            when(userRepository.findById("staff-1")).thenReturn(Optional.of(staffUser));

            Complaint result = complaintService.assignComplaint("nonexistent", "staff-1");

            assertThat(result).isNull();
        }

        @Test
        @DisplayName("should return null when staff not found")
        void shouldReturnNullWhenStaffNotFound() {
            when(complaintRepository.findById("complaint-1")).thenReturn(Optional.of(complaint));
            when(userRepository.findById("nonexistent")).thenReturn(Optional.empty());

            Complaint result = complaintService.assignComplaint("complaint-1", "nonexistent");

            assertThat(result).isNull();
        }
    }

    @Nested
    @DisplayName("updateComplaintGeneric")
    class UpdateComplaintGeneric {

        @Test
        @DisplayName("should save and return the complaint")
        void shouldSaveAndReturn() {
            when(complaintRepository.save(complaint)).thenReturn(complaint);

            Complaint result = complaintService.updateComplaintGeneric(complaint);

            assertThat(result).isEqualTo(complaint);
            verify(complaintRepository).save(complaint);
        }
    }
}
