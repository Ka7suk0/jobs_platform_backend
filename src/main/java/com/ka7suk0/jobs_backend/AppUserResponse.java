package com.ka7suk0.jobs_backend;

public record AppUserResponse(
        Long id,
        String username,
        AppUserRole role
) {}
