package com.ka7suk0.jobs_backend;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Authentication Unit Tests")
class AppUserServiceTest {
    // ~~~~~ Dependencies ~~~~~
    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AppUserService appUserService;

    // ~~~~~ Test data ~~~~~
    private AppUserResponse expectedUser;
    private AppUserCreateRequest userToCreate;
    private AppUser savedUser;

    @BeforeEach
    void setUp() {
        expectedUser = new AppUserResponse(
                3L,
                "newuser",
                AppUserRole.USER);

        userToCreate = new AppUserCreateRequest(
                "newuser",
                "plainPassword123");

        savedUser = AppUser.builder()
                .id(3L)
                .username("newuser")
                .passwordHash("encodedPassword")
                .role(AppUserRole.USER)
                .build();
    }

    @Nested
    @DisplayName("Create User Tests - Service layer")
    class CreateUserTestsServiceLayer {
        @Test
        @DisplayName("Should create appUser successfully")
        void shouldCreateUserSuccessfully() {
            // ~~~~~ Simulation ~~~~~
            when(appUserRepository.findByUsername("newuser"))
                    .thenReturn(Optional.empty());

            when(passwordEncoder.encode("plainPassword123"))
                    .thenReturn("encodedPassword");

            when(appUserRepository.save(any(AppUser.class)))
                    .thenReturn(savedUser);

            // ~~~~~ Action to test ~~~~~
            AppUserResponse result = appUserService.createUser(userToCreate);

            // ~~~~~ Verifying results ~~~~~
            assertNotNull(result);
            assertEquals(expectedUser, result);
            verify(appUserRepository, times(1))
                    .findByUsername("newuser");
            verify(passwordEncoder, times(1))
                    .encode("plainPassword123");
            ArgumentCaptor<AppUser> userCaptor =
                    ArgumentCaptor.forClass(AppUser.class);
            verify(appUserRepository, times(1))
                    .save(userCaptor.capture());
            AppUser entityToSave = userCaptor.getValue();
            assertEquals("newuser", entityToSave.getUsername());
            assertEquals("encodedPassword", entityToSave.getPasswordHash());
            assertEquals(AppUserRole.USER, entityToSave.getRole());
        }

        @Test
        @DisplayName("Should not create appUser with same username")
        void shouldNotCreateUserWithSameUsername() {
            // ~~~~~ Simulation ~~~~~
            when(appUserRepository.findByUsername("newuser"))
                    .thenReturn(Optional.of(savedUser));

            // ~~~~~ Action to test ~~~~~
            AppUserAlreadyExistsException exception =
                    assertThrows(
                            AppUserAlreadyExistsException.class,
                            () -> appUserService.createUser(userToCreate)
                    );

            // ~~~~~ Verifying results ~~~~~
            assertEquals("Username already exists", exception.getMessage());

            verify(appUserRepository, times(1))
                    .findByUsername("newuser");

            verify(passwordEncoder, never())
                    .encode(anyString());

            verify(appUserRepository, never())
                    .save(any(AppUser.class));
        }
    }
    @Nested
    @DisplayName("Login Tests - Service layer")
    class LoginTestsServiceLayer {
        @Test
        @DisplayName("Login with valid credentials should return a token")
        void login_WithValidCredentials_ReturnsToken() {
            String username = "testuser";
            String rawPassword = "testPassword123";
            String passwordHash = "$2a$12$exampleHash";

            AppUser user = AppUser.builder()
                    .id(1L)
                    .username(username)
                    .passwordHash(passwordHash)
                    .role(AppUserRole.USER)
                    .build();

            AppUserLoginRequest request =
                    new AppUserLoginRequest(username, rawPassword);

            when(appUserRepository.findByUsername(username))
                    .thenReturn(Optional.of(user));

            when(passwordEncoder.matches(rawPassword, passwordHash))
                    .thenReturn(true);

            when(jwtService.generateToken(user))
                    .thenReturn("fake-jwt-token");

            AppUserLoginResponse response = appUserService.login(request);

            assertNotNull(response);
            assertEquals("fake-jwt-token", response.token());
            assertEquals("Bearer", response.tokenType());

            verify(appUserRepository).findByUsername(username);
            verify(passwordEncoder).matches(rawPassword, passwordHash);
            verify(jwtService).generateToken(user);
        }
        @Test
        @DisplayName("Login with nonexistent username should throw invalid credentials")
        void login_WithNonexistentUsername_ThrowsInvalidCredentials() {

            String username = "unknownuser";

            AppUserLoginRequest request =
                    new AppUserLoginRequest(username, "testPassword123");

            when(appUserRepository.findByUsername(username))
                    .thenReturn(Optional.empty());

            assertThrows(
                    AppUserInvalidCredentialsException.class,
                    () -> appUserService.login(request)
            );

            verify(appUserRepository).findByUsername(username);

            verifyNoInteractions(passwordEncoder);
            verifyNoInteractions(jwtService);
        }
        @Test
        @DisplayName("Login with incorrect password should throw invalid credentials")
        void login_WithIncorrectPassword_ThrowsInvalidCredentials() {

            String username = "testuser";
            String rawPassword = "wrongPassword";
            String passwordHash = "$2a$12$exampleHash";

            AppUser user = AppUser.builder()
                    .id(1L)
                    .username(username)
                    .passwordHash(passwordHash)
                    .role(AppUserRole.USER)
                    .build();

            AppUserLoginRequest request =
                    new AppUserLoginRequest(username, rawPassword);

            when(appUserRepository.findByUsername(username))
                    .thenReturn(Optional.of(user));

            when(passwordEncoder.matches(rawPassword, passwordHash))
                    .thenReturn(false);

            assertThrows(
                    AppUserInvalidCredentialsException.class,
                    () -> appUserService.login(request)
            );

            verify(appUserRepository).findByUsername(username);
            verify(passwordEncoder).matches(rawPassword, passwordHash);

            verifyNoInteractions(jwtService);
        }
    }
}
