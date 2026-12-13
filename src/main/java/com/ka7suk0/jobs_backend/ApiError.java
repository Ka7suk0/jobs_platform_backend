package com.ka7suk0.jobs_backend;

public record ApiError(
        int status,
        String message
) {

}
