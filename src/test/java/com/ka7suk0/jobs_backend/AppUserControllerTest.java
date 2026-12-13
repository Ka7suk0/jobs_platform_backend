package com.ka7suk0.jobs_backend;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Nested;
import org.springframework.context.annotation.Import;

import tools.jackson.databind.json.JsonMapper;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AppUserController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
@DisplayName("AppUser Controller Web Tests")
class AppUserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @MockitoBean
    private AppUserService appUserService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private AppUserRepository appUserRepository;

    private final AppUserCreateRequest validRequest =
            new AppUserCreateRequest("testuser", "testPassword123");

    private final AppUserResponse expectedResponse =
            new AppUserResponse(1L, "testuser", AppUserRole.USER);

    @Nested
    @DisplayName("Create AppUser - Controller layer")
    class CreateUserTestsControllerLayer {
        @Test
        @DisplayName("Should register a user and return HTTP 201")
        void createUser_ReturnsCreated() throws Exception {

            when(appUserService.createUser(any(AppUserCreateRequest.class)))
                    .thenReturn(expectedResponse);

            mockMvc.perform(post("/api/auth/signup")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(validRequest)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(1L))
                    .andExpect(jsonPath("$.username").value("testuser"))
                    .andExpect(jsonPath("$.role").value("USER"));
        }

        @Test
        @DisplayName("Should return HTTP 409 when username already exists")
        void createUser_WhenDuplicate_ReturnsConflict() throws Exception {

            when(appUserService.createUser(any(AppUserCreateRequest.class)))
                    .thenThrow(
                            new AppUserAlreadyExistsException("Username already exists")
                    );

            mockMvc.perform(post("/api/auth/signup")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(validRequest)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message")
                            .value("Username already exists"));
        }
    }
    @Nested
    @DisplayName("Login Tests - Controller layer")
    class LoginTestsControllerLayer {
        @Test
        @DisplayName("Login with valid credentials should return 200 and token")
        void login_WithValidCredentials_ReturnsOk() throws Exception {

            AppUserLoginRequest request =
                    new AppUserLoginRequest("testuser", "testPassword123");

            AppUserLoginResponse expectedResponse =
                    new AppUserLoginResponse("fake-jwt-token", "Bearer");

            when(appUserService.login(any(AppUserLoginRequest.class)))
                    .thenReturn(expectedResponse);

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").value("fake-jwt-token"))
                    .andExpect(jsonPath("$.tokenType").value("Bearer"));
        }

        @Test
        @DisplayName("Login with invalid credentials should return 401")
        void login_WithInvalidCredentials_ReturnsUnauthorized() throws Exception {
            AppUserLoginRequest request =
                    new AppUserLoginRequest("testuser", "wrongPassword");

            when(appUserService.login(any(AppUserLoginRequest.class)))
                    .thenThrow(new AppUserInvalidCredentialsException(
                            "Invalid username or password"
                    ));

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.status").value(401))
                    .andExpect(jsonPath("$.message")
                            .value("Invalid username or password"));
        }
        @Test
        @DisplayName("Login with missing credentials should return 400")
        void login_WithMissingCredentials_ReturnsBadRequest() throws Exception {

            String invalidJson = """
            {
                "username": "",
                "password": ""
            }
            """;

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(appUserService);
        }
        @Test
        @DisplayName("Login with invalid user (too short) should return 400")
        void login_WithInvalidUser_ReturnsBadRequest() throws Exception {
            AppUserCreateRequest request = new AppUserCreateRequest(
                    "a",
                    "password123"
            );

            mockMvc.perform(post("/api/auth/signup")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400));
        }
    }
}