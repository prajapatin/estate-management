package com.estate.backend.service;

import com.estate.backend.model.Role;
import com.estate.backend.model.User;
import com.estate.backend.repository.UserRepository;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User manager;
    private User resident;
    private User staff;

    @BeforeEach
    void setUp() {
        manager = User.builder()
                .id("manager-1")
                .name("Test Manager")
                .email("manager@estate.com")
                .password("password")
                .role(Role.MANAGER)
                .build();

        resident = User.builder()
                .id("resident-1")
                .name("Test Resident")
                .email("resident@estate.com")
                .password("password")
                .role(Role.RESIDENT)
                .build();

        staff = User.builder()
                .id("staff-1")
                .name("Test Staff")
                .email("staff@estate.com")
                .password("password")
                .role(Role.STAFF)
                .build();
    }

    @Nested
    @DisplayName("createUser")
    class CreateUser {

        @Test
        @DisplayName("should save and return the user")
        void shouldSaveAndReturnUser() {
            when(userRepository.save(any(User.class))).thenReturn(resident);

            User result = userService.createUser(resident);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo("resident-1");
            assertThat(result.getEmail()).isEqualTo("resident@estate.com");
            verify(userRepository, times(1)).save(resident);
        }
    }

    @Nested
    @DisplayName("getAllUsers")
    class GetAllUsers {

        @Test
        @DisplayName("should return all users")
        void shouldReturnAllUsers() {
            when(userRepository.findAll()).thenReturn(List.of(manager, resident, staff));

            List<User> result = userService.getAllUsers();

            assertThat(result).hasSize(3);
            verify(userRepository, times(1)).findAll();
        }

        @Test
        @DisplayName("should return empty list when no users exist")
        void shouldReturnEmptyListWhenNoUsers() {
            when(userRepository.findAll()).thenReturn(List.of());

            List<User> result = userService.getAllUsers();

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("getUserById")
    class GetUserById {

        @Test
        @DisplayName("should return user when found")
        void shouldReturnUserWhenFound() {
            when(userRepository.findById("manager-1")).thenReturn(Optional.of(manager));

            Optional<User> result = userService.getUserById("manager-1");

            assertThat(result).isPresent();
            assertThat(result.get().getName()).isEqualTo("Test Manager");
        }

        @Test
        @DisplayName("should return empty when user not found")
        void shouldReturnEmptyWhenNotFound() {
            when(userRepository.findById("nonexistent")).thenReturn(Optional.empty());

            Optional<User> result = userService.getUserById("nonexistent");

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("getUsersByRole")
    class GetUsersByRole {

        @Test
        @DisplayName("should return users with matching role")
        void shouldReturnUsersWithMatchingRole() {
            when(userRepository.findByRole(Role.STAFF)).thenReturn(List.of(staff));

            List<User> result = userService.getUsersByRole(Role.STAFF);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getRole()).isEqualTo(Role.STAFF);
        }

        @Test
        @DisplayName("should return empty list when no users match role")
        void shouldReturnEmptyWhenNoMatch() {
            when(userRepository.findByRole(Role.MANAGER)).thenReturn(List.of());

            List<User> result = userService.getUsersByRole(Role.MANAGER);

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("authenticate")
    class Authenticate {

        @Test
        @DisplayName("should return user on valid credentials")
        void shouldReturnUserOnValidCredentials() {
            when(userRepository.findByEmail("manager@estate.com")).thenReturn(Optional.of(manager));

            Optional<User> result = userService.authenticate("manager@estate.com", "password");

            assertThat(result).isPresent();
            assertThat(result.get().getId()).isEqualTo("manager-1");
        }

        @Test
        @DisplayName("should return empty on wrong password")
        void shouldReturnEmptyOnWrongPassword() {
            when(userRepository.findByEmail("manager@estate.com")).thenReturn(Optional.of(manager));

            Optional<User> result = userService.authenticate("manager@estate.com", "wrongpassword");

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("should return empty on non-existent email")
        void shouldReturnEmptyOnNonExistentEmail() {
            when(userRepository.findByEmail("unknown@estate.com")).thenReturn(Optional.empty());

            Optional<User> result = userService.authenticate("unknown@estate.com", "password");

            assertThat(result).isEmpty();
        }
    }
}
