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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
    private AppUserDTO expectedUser;
    private CreateAppUserDTO userToCreate;
    private AppUser savedUser;

    @BeforeEach
    void setUp() {
        expectedUser = AppUserDTO.builder()
                .id(3L)
                .username("newuser")
                .role("USER")
                .build();

        userToCreate = CreateAppUserDTO.builder()
                .username("newuser")
                .password("plainPassword123")
                .build();

        savedUser = AppUser.builder()
                .id(3L)
                .username("newuser")
                .passwordHash("encodedPassword")
                .role("USER")
                .build();
    }

    @Nested
    @DisplayName("Create User Tests")
    class CreateUserTests {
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
            AppUserDTO result = appUserService.createUser(userToCreate);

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
            assertEquals("USER", entityToSave.getRole());
        }
    }
}
