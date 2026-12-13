package com.ka7suk0.jobs_backend;

import java.time.LocalDateTime;

public record JobPostingResponse(
    Long id,
    String title,
    String description,
    boolean isActive,
    LocalDateTime createdAt
) {}
