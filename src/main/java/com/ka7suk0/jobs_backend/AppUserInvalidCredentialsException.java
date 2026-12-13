package com.ka7suk0.jobs_backend;

public class AppUserInvalidCredentialsException extends RuntimeException {
    public AppUserInvalidCredentialsException(String message) {
        super(message);
    }
}
