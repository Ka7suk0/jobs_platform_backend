package com.ka7suk0.jobs_backend;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AppUserService {
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public AppUserService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AppUserResponse createUser(AppUserCreateRequest userCreateRequest) {
        if (appUserRepository.findByUsername(userCreateRequest.username()).isPresent()) {
            throw new AppUserAlreadyExistsException("Username already exists");
        }
        AppUser userToCreate = new AppUser(
                null,
                userCreateRequest.username(),
                passwordEncoder.encode(userCreateRequest.password()),
                AppUserRole.USER
        );
        AppUser savedUser = appUserRepository.save(userToCreate);

        return new AppUserResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getRole()
        );
    }
}
