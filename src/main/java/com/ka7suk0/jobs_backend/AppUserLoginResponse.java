package com.ka7suk0.jobs_backend;

public record AppUserLoginResponse(
        String token,
        String tokenType
) {}