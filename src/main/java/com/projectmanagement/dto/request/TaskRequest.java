package com.projectmanagement.dto.request;

import com.projectmanagement.enums.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TaskRequest(
        @NotBlank(message = "Task title is required")
        @Size(max = 150, message = "Task title must be at most 150 characters")
        String title,

        @Size(max = 500, message = "Description must be at most 500 characters")
        String description,

        /** Optional - defaults to PENDING. */
        TaskStatus status,

        /** Optional - developer to allocate this task to. */
        Long resourceId) {
}
