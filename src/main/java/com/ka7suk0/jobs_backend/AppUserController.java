package com.ka7suk0.jobs_backend;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AppUserController {

    private final AppUserService appUserService;

    public AppUserController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    @PostMapping("/signup")
    public ResponseEntity<AppUserResponse> createUser(
            @Valid @RequestBody AppUserCreateRequest request
    ) {
        AppUserResponse createdUser = appUserService.createUser(request);

        return ResponseEntity
                .created(
                        ServletUriComponentsBuilder
                                .fromCurrentRequest()
                                .path("/{id}")
                                .buildAndExpand(createdUser.id())
                                .toUri()
                )
                .body(createdUser);
    }
    @PostMapping("/login")
    public ResponseEntity<AppUserLoginResponse> login(
            @Valid @RequestBody AppUserLoginRequest request
    ) {
        AppUserLoginResponse response = appUserService.login(request);

        return ResponseEntity.ok(response);
    }
}
