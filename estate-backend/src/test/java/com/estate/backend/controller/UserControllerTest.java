package com.estate.backend.controller;

import com.estate.backend.model.Role;
import com.estate.backend.model.User;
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

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    private User manager;
    private User resident;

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
    }

    @Nested
    @DisplayName("POST /api/users/register")
    class Register {

        @Test
        @DisplayName("should register a new user and return 200")
        void shouldRegisterUser() throws Exception {
            when(userService.createUser(any(User.class))).thenReturn(resident);

            mockMvc.perform(post("/api/users/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(resident)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value("resident-1"))
                    .andExpect(jsonPath("$.name").value("Test Resident"))
                    .andExpect(jsonPath("$.email").value("resident@estate.com"))
                    .andExpect(jsonPath("$.role").value("RESIDENT"));
        }
    }

    @Nested
    @DisplayName("POST /api/users/login")
    class Login {

        @Test
        @DisplayName("should return user on valid credentials")
        void shouldReturnUserOnValidCredentials() throws Exception {
            when(userService.authenticate("manager@estate.com", "password"))
                    .thenReturn(Optional.of(manager));

            mockMvc.perform(post("/api/users/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    Map.of("email", "manager@estate.com", "password", "password"))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value("manager-1"))
                    .andExpect(jsonPath("$.role").value("MANAGER"));
        }

        @Test
        @DisplayName("should return 401 on invalid credentials")
        void shouldReturn401OnInvalidCredentials() throws Exception {
            when(userService.authenticate("manager@estate.com", "wrong"))
                    .thenReturn(Optional.empty());

            mockMvc.perform(post("/api/users/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    Map.of("email", "manager@estate.com", "password", "wrong"))))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("GET /api/users")
    class GetAllUsers {

        @Test
        @DisplayName("should return all users")
        void shouldReturnAllUsers() throws Exception {
            when(userService.getAllUsers()).thenReturn(List.of(manager, resident));

            mockMvc.perform(get("/api/users"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[0].id").value("manager-1"))
                    .andExpect(jsonPath("$[1].id").value("resident-1"));
        }

        @Test
        @DisplayName("should return empty list when no users")
        void shouldReturnEmptyList() throws Exception {
            when(userService.getAllUsers()).thenReturn(List.of());

            mockMvc.perform(get("/api/users"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }
    }

    @Nested
    @DisplayName("GET /api/users/{id}")
    class GetUserById {

        @Test
        @DisplayName("should return user when found")
        void shouldReturnUserWhenFound() throws Exception {
            when(userService.getUserById("manager-1")).thenReturn(Optional.of(manager));

            mockMvc.perform(get("/api/users/manager-1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value("manager-1"))
                    .andExpect(jsonPath("$.name").value("Test Manager"));
        }

        @Test
        @DisplayName("should return 404 when user not found")
        void shouldReturn404WhenNotFound() throws Exception {
            when(userService.getUserById("nonexistent")).thenReturn(Optional.empty());

            mockMvc.perform(get("/api/users/nonexistent"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("GET /api/users/role/{role}")
    class GetUsersByRole {

        @Test
        @DisplayName("should return users with matching role")
        void shouldReturnUsersWithRole() throws Exception {
            when(userService.getUsersByRole(Role.MANAGER)).thenReturn(List.of(manager));

            mockMvc.perform(get("/api/users/role/MANAGER"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].role").value("MANAGER"));
        }
    }
}
