package com.ka7suk0.jobs_backend;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AppUserService {
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AppUserService(AppUserRepository appUserRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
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
    public AppUserLoginResponse login(AppUserLoginRequest request) {
        AppUser user = appUserRepository.findByUsername(request.username())
                .orElseThrow(() -> new AppUserInvalidCredentialsException(
                        "Invalid username or password"
                ));

        if (!passwordEncoder.matches(
                request.password(),
                user.getPasswordHash()
        )) {
            throw new AppUserInvalidCredentialsException(
                    "Invalid username or password"
            );
        }

        String token = jwtService.generateToken(user);

        return new AppUserLoginResponse(token, "Bearer");
    }
}
