package com.projectmanagement.mapper;

import com.projectmanagement.dto.response.ProjectResponse;
import com.projectmanagement.dto.response.ResourceResponse;
import com.projectmanagement.dto.response.TaskResponse;
import com.projectmanagement.entity.Project;
import com.projectmanagement.entity.Resource;
import com.projectmanagement.entity.Task;

public final class EntityMapper {

    private EntityMapper() {
    }

    public static ResourceResponse toResponse(Resource r) {
        return new ResourceResponse(r.getId(), r.getName(), r.getEmail(), r.getDesignation(), r.getStatus());
    }

    public static TaskResponse toResponse(Task t) {
        Resource r = t.getAssignedResource();
        return new TaskResponse(t.getId(), t.getTitle(), t.getDescription(), t.getStatus(),
                t.getProject().getId(),
                r == null ? null : r.getId(),
                r == null ? null : r.getName());
    }

    public static ProjectResponse toResponse(Project p, boolean detail) {
        return new ProjectResponse(p.getId(), p.getName(), p.getDescription(), p.getStartDate(), p.getEndDate(),
                p.getTasks().size(), p.getResources().size(),
                detail ? p.getTasks().stream().map(EntityMapper::toResponse).toList() : null,
                detail ? p.getResources().stream().map(EntityMapper::toResponse).toList() : null);
    }
}
