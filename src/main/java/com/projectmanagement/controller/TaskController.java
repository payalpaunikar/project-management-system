package com.projectmanagement.controller;

import com.projectmanagement.dto.request.TaskRequest;
import com.projectmanagement.dto.response.ApiResponse;
import com.projectmanagement.dto.response.PageResponse;
import com.projectmanagement.dto.response.TaskResponse;
import com.projectmanagement.enums.TaskStatus;
import com.projectmanagement.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping("/projects/{projectId}/tasks")
    public ResponseEntity<ApiResponse<TaskResponse>> create(@PathVariable Long projectId,
                                                            @Valid @RequestBody TaskRequest request) {
        return ApiResponse.created("Task created successfully", taskService.create(projectId, request));
    }

    @GetMapping("/projects/{projectId}/tasks")
    public ResponseEntity<ApiResponse<PageResponse<TaskResponse>>> getByProject(
            @PathVariable Long projectId,
            @RequestParam(required = false) TaskStatus status,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return ApiResponse.ok("Tasks fetched successfully", taskService.getByProject(projectId, status, pageable));
    }

    @GetMapping("/tasks/{id}")
    public ResponseEntity<ApiResponse<TaskResponse>> getById(@PathVariable Long id) {
        return ApiResponse.ok("Task fetched successfully", taskService.getById(id));
    }

    @PutMapping("/tasks/{id}")
    public ResponseEntity<ApiResponse<TaskResponse>> update(@PathVariable Long id,
                                                            @Valid @RequestBody TaskRequest request) {
        return ApiResponse.ok("Task updated successfully", taskService.update(id, request));
    }

    @PatchMapping("/tasks/{id}/status")
    public ResponseEntity<ApiResponse<TaskResponse>> updateStatus(@PathVariable Long id,
                                                                  @RequestParam TaskStatus status) {
        return ApiResponse.ok("Task status updated", taskService.updateStatus(id, status));
    }

    @PutMapping("/tasks/{taskId}/assign/{resourceId}")
    public ResponseEntity<ApiResponse<TaskResponse>> assign(@PathVariable Long taskId,
                                                            @PathVariable Long resourceId) {
        return ApiResponse.ok("Task assigned successfully", taskService.assignResource(taskId, resourceId));
    }

    @PutMapping("/tasks/{taskId}/unassign")
    public ResponseEntity<ApiResponse<TaskResponse>> unassign(@PathVariable Long taskId) {
        return ApiResponse.ok("Task unassigned successfully", taskService.unassignResource(taskId));
    }

    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        taskService.delete(id);
        return ApiResponse.ok("Task deleted successfully", null);
    }
}
