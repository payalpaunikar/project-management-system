package com.projectmanagement.dto.request;

import com.projectmanagement.enums.ResourceStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ResourceRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must be at most 100 characters")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        String email,

        @Size(max = 100, message = "Designation must be at most 100 characters")
        String designation,

        @NotNull(message = "Status is required (AVAILABLE or UNAVAILABLE)")
        ResourceStatus status) {
}
