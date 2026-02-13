package com.estate.backend.service;

import com.estate.backend.model.Role;
import com.estate.backend.model.Skill;
import com.estate.backend.model.StaffProfile;
import com.estate.backend.model.User;
import com.estate.backend.repository.StaffProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StaffServiceTest {

    @Mock
    private StaffProfileRepository staffProfileRepository;

    @InjectMocks
    private StaffService staffService;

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
    @DisplayName("createStaffProfile")
    class CreateStaffProfile {

        @Test
        @DisplayName("should save and return the staff profile")
        void shouldSaveAndReturn() {
            when(staffProfileRepository.save(any(StaffProfile.class))).thenReturn(staffProfile);

            StaffProfile result = staffService.createStaffProfile(staffProfile);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo("profile-1");
            assertThat(result.getUser()).isEqualTo(staffUser);
            verify(staffProfileRepository).save(staffProfile);
        }
    }

    @Nested
    @DisplayName("getProfileByUser")
    class GetProfileByUser {

        @Test
        @DisplayName("should return profile when found")
        void shouldReturnProfileWhenFound() {
            when(staffProfileRepository.findByUserId("staff-1")).thenReturn(Optional.of(staffProfile));

            Optional<StaffProfile> result = staffService.getProfileByUser(staffUser);

            assertThat(result).isPresent();
            assertThat(result.get().getUser()).isEqualTo(staffUser);
        }

        @Test
        @DisplayName("should return empty when profile not found")
        void shouldReturnEmptyWhenNotFound() {
            when(staffProfileRepository.findByUserId("staff-1")).thenReturn(Optional.empty());

            Optional<StaffProfile> result = staffService.getProfileByUser(staffUser);

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("findAvailableStaffBySkill")
    class FindAvailableStaffBySkill {

        @Test
        @DisplayName("should return available staff with matching skill")
        void shouldReturnAvailableStaffWithSkill() {
            when(staffProfileRepository.findBySkillsContainingAndIsAvailableTrue(Skill.PLUMBER))
                    .thenReturn(List.of(staffProfile));

            List<StaffProfile> result = staffService.findAvailableStaffBySkill(Skill.PLUMBER);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getSkills()).contains(Skill.PLUMBER);
        }

        @Test
        @DisplayName("should return empty list when no available staff")
        void shouldReturnEmptyWhenNoAvailableStaff() {
            when(staffProfileRepository.findBySkillsContainingAndIsAvailableTrue(Skill.ELECTRICIAN))
                    .thenReturn(List.of());

            List<StaffProfile> result = staffService.findAvailableStaffBySkill(Skill.ELECTRICIAN);

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("updateAvailability")
    class UpdateAvailability {

        @Test
        @DisplayName("should update availability when profile exists")
        void shouldUpdateAvailabilityWhenExists() {
            when(staffProfileRepository.findById("profile-1")).thenReturn(Optional.of(staffProfile));
            when(staffProfileRepository.save(any(StaffProfile.class))).thenAnswer(inv -> inv.getArgument(0));

            staffService.updateAvailability("profile-1", false);

            verify(staffProfileRepository).save(argThat(p -> !p.isAvailable()));
        }

        @Test
        @DisplayName("should do nothing when profile not found")
        void shouldDoNothingWhenNotFound() {
            when(staffProfileRepository.findById("nonexistent")).thenReturn(Optional.empty());

            staffService.updateAvailability("nonexistent", false);

            verify(staffProfileRepository, never()).save(any());
        }
    }
}
