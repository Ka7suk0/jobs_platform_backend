package com.ka7suk0.jobs_backend;

public class JobPostingDoesntExistsException extends RuntimeException {
    public JobPostingDoesntExistsException(String message) {
        super(message);
    }
}
