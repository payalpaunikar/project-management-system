package com.projectmanagement.dto.response;

import com.projectmanagement.enums.TaskStatus;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        Long projectId,
        Long assignedResourceId,
        String assignedResourceName) {
}
