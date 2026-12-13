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
    @DisplayName("Create User Tests - Controller layer")
    class CreateUserTestsControllerLayer {
        @Test
        @DisplayName("Should create appUser successfully")
        void shouldCreateUserSuccessfully(){
            // ~~~~~ Simulation ~~~~~
            when(appUserService.createUser(userToCreate))
                    .thenReturn(expectedUser);

            // ~~~~~ Action to test ~~~~~

            // ~~~~~ Verifying results ~~~~~
        }
    }
}
