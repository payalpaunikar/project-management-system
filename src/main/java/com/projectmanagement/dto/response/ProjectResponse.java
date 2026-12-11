package com.projectmanagement.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProjectResponse(
        Long id,
        String name,
        String description,
        LocalDate startDate,
        LocalDate endDate,
        int taskCount,
        int resourceCount,
        List<TaskResponse> tasks,
        List<ResourceResponse> resources) {
}

