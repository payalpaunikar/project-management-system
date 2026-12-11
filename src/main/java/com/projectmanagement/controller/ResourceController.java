package com.projectmanagement.controller;

import com.projectmanagement.dto.request.ResourceRequest;
import com.projectmanagement.dto.response.ApiResponse;
import com.projectmanagement.dto.response.PageResponse;
import com.projectmanagement.dto.response.ResourceResponse;
import com.projectmanagement.dto.response.TaskResponse;
import com.projectmanagement.enums.ResourceStatus;
import com.projectmanagement.service.ResourceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/resources")
@RequiredArgsConstructor
public class ResourceController {

    private final ResourceService resourceService;

    @PostMapping
    public ResponseEntity<ApiResponse<ResourceResponse>> create(@Valid @RequestBody ResourceRequest request) {
        return ApiResponse.created("Resource created successfully", resourceService.create(request));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ResourceResponse>>> getAll(
            @RequestParam(required = false) ResourceStatus status,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return ApiResponse.ok("Resources fetched successfully", resourceService.getAll(status, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ResourceResponse>> getById(@PathVariable Long id) {
        return ApiResponse.ok("Resource fetched successfully", resourceService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ResourceResponse>> update(@PathVariable Long id,
                                                                @Valid @RequestBody ResourceRequest request) {
        return ApiResponse.ok("Resource updated successfully", resourceService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        resourceService.delete(id);
        return ApiResponse.ok("Resource deleted successfully", null);
    }

    /** Which tasks is this developer assigned to? */
    @GetMapping("/{id}/tasks")
    public ResponseEntity<ApiResponse<PageResponse<TaskResponse>>> getTasks(
            @PathVariable Long id,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return ApiResponse.ok("Resource tasks fetched successfully", resourceService.getTasks(id, pageable));
    }
}
