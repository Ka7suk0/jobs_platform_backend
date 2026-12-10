package com.ka7suk0.jobs_backend;

public class AppUserAlreadyExistsException extends RuntimeException {
    public AppUserAlreadyExistsException(String message) {
        super(message);
    }
}
