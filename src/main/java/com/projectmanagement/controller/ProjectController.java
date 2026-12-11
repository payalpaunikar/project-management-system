package com.projectmanagement.controller;

import com.projectmanagement.dto.request.ProjectRequest;
import com.projectmanagement.dto.response.ApiResponse;
import com.projectmanagement.dto.response.PageResponse;
import com.projectmanagement.dto.response.ProjectResponse;
import com.projectmanagement.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    public ResponseEntity<ApiResponse<ProjectResponse>> create(@Valid @RequestBody ProjectRequest request) {
        return ApiResponse.created("Project created successfully", projectService.create(request));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ProjectResponse>>> getAll(
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return ApiResponse.ok("Projects fetched successfully", projectService.getAll(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProjectResponse>> getById(@PathVariable Long id) {
        return ApiResponse.ok("Project fetched successfully", projectService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProjectResponse>> update(@PathVariable Long id,
                                                               @Valid @RequestBody ProjectRequest request) {
        return ApiResponse.ok("Project updated successfully", projectService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        projectService.delete(id);
        return ApiResponse.ok("Project deleted successfully", null);
    }

    @PostMapping("/{projectId}/resources/{resourceId}")
    public ResponseEntity<ApiResponse<ProjectResponse>> addResource(@PathVariable Long projectId,
                                                                    @PathVariable Long resourceId) {
        return ApiResponse.ok("Resource added to project", projectService.addResource(projectId, resourceId));
    }

    @DeleteMapping("/{projectId}/resources/{resourceId}")
    public ResponseEntity<ApiResponse<ProjectResponse>> removeResource(@PathVariable Long projectId,
                                                                       @PathVariable Long resourceId) {
        return ApiResponse.ok("Resource removed from project", projectService.removeResource(projectId, resourceId));
    }
}
