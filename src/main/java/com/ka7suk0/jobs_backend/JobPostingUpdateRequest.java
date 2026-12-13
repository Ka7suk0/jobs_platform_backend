package com.ka7suk0.jobs_backend;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JobPostingUpdateRequest(
        @NotBlank(message = "Title is required")
        @Size(min = 5, max = 100, message = "Title must be bewteen 5 and 100 characters")
        String title,

        @NotBlank(message = "Description is required")
        @Size(min = 5, max = 300, message = "Description must be bewteen 5 and 300 characters")
        String description,

        @NotBlank(message = "isActive is required")
        Boolean isActive
) {}
