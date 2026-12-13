package com.ka7suk0.jobs_backend;

import jakarta.validation.constraints.NotBlank;

public record AppUserLoginRequest(
        @NotBlank(message = "Username is required")
        String username,

        @NotBlank(message = "Password is required")
        String password
) {}
