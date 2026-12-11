package com.projectmanagement.service;

import com.projectmanagement.dto.request.TaskRequest;
import com.projectmanagement.dto.response.PageResponse;
import com.projectmanagement.dto.response.TaskResponse;
import com.projectmanagement.entity.Project;
import com.projectmanagement.entity.Resource;
import com.projectmanagement.entity.Task;
import com.projectmanagement.enums.ResourceStatus;
import com.projectmanagement.enums.TaskStatus;
import com.projectmanagement.exception.InvalidOperationException;
import com.projectmanagement.exception.ResourceNotAvailableException;
import com.projectmanagement.exception.ResourceNotFoundException;
import com.projectmanagement.exception.ResourceOverAllocatedException;
import com.projectmanagement.mapper.EntityMapper;
import com.projectmanagement.repository.ProjectRepository;
import com.projectmanagement.repository.ResourceRepository;
import com.projectmanagement.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final ResourceRepository resourceRepository;

    @Value("${app.allocation.max-active-tasks:2}")
    private int maxActiveTasks;

    @Transactional(rollbackFor = Exception.class)
    public TaskResponse create(Long projectId, TaskRequest req) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));
        Task t = new Task();
        t.setProject(project);
        t.setTitle(req.title());
        t.setDescription(req.description());
        t.setStatus(req.status() == null ? TaskStatus.PENDING : req.status());
        if (req.resourceId() != null) {
            assign(t, req.resourceId());
        }
        Task saved = taskRepository.save(t);
        log.info("Task created id={} projectId={}", saved.getId(), projectId);
        return EntityMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<TaskResponse> getByProject(Long projectId, TaskStatus status, Pageable pageable) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project", projectId);
        }
        Page<Task> page = status == null
                ? taskRepository.findByProjectId(projectId, pageable)
                : taskRepository.findByProjectIdAndStatus(projectId, status, pageable);
        return PageResponse.from(page.map(EntityMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public TaskResponse getById(Long id) {
        return EntityMapper.toResponse(find(id));
    }

    @Transactional(rollbackFor = Exception.class)
    public TaskResponse update(Long id, TaskRequest req) {
        Task t = find(id);
        t.setTitle(req.title());
        t.setDescription(req.description());
        if (req.status() != null) {
            t.setStatus(req.status());
        }
        if (req.resourceId() != null) {
            assign(t, req.resourceId());
        } else if (t.getAssignedResource() != null) {
            // e.g. a COMPLETED task re-opened: make sure the owner is still within the limit
            ensureWithinLimit(t, t.getAssignedResource());
        }
        log.info("Task updated id={}", id);
        return EntityMapper.toResponse(t);
    }

    @Transactional(rollbackFor = Exception.class)
    public TaskResponse updateStatus(Long id, TaskStatus status) {
        Task t = find(id);
        t.setStatus(status);
        if (t.getAssignedResource() != null) {
            ensureWithinLimit(t, t.getAssignedResource());
        }
        log.info("Task status changed id={} status={}", id, status);
        return EntityMapper.toResponse(t);
    }

    @Transactional(rollbackFor = Exception.class)
    public TaskResponse assignResource(Long taskId, Long resourceId) {
        Task t = find(taskId);
        assign(t, resourceId);
        log.info("Task {} assigned to resource {}", taskId, resourceId);
        return EntityMapper.toResponse(t);
    }

    @Transactional(rollbackFor = Exception.class)
    public TaskResponse unassignResource(Long taskId) {
        Task t = find(taskId);
        t.setAssignedResource(null);
        log.info("Task {} unassigned", taskId);
        return EntityMapper.toResponse(t);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        taskRepository.delete(find(id));
        log.info("Task deleted id={}", id);
    }

    // ------------------------------------------------------------------
    //  Allocation rules
    // ------------------------------------------------------------------

    private void assign(Task task, Long resourceId) {
        // lock the resource row so concurrent requests are checked one at a time
        Resource resource = resourceRepository.findByIdForUpdate(resourceId)
                .orElseThrow(() -> new ResourceNotFoundException("Resource", resourceId));

        Long projectId = task.getProject().getId();
        if (!projectRepository.existsByIdAndResources_Id(projectId, resourceId)) {
            throw new InvalidOperationException("Resource '" + resource.getName()
                    + "' is not part of this project's team. Add the resource to the project first.");
        }

        boolean alreadyOwner = task.getAssignedResource() != null
                && task.getAssignedResource().getId().equals(resourceId);

        // Rule 1: only AVAILABLE resources can be given a NEW task
        if (!alreadyOwner && resource.getStatus() != ResourceStatus.AVAILABLE) {
            throw new ResourceNotAvailableException(resource.getName(), resource.getStatus());
        }

        // Rule 2: max N active tasks per resource within the same project
        ensureWithinLimit(task, resource);

        task.setAssignedResource(resource);
    }

    private void ensureWithinLimit(Task task, Resource resource) {
        if (task.getStatus() == TaskStatus.COMPLETED) {
            return; // finished work does not count as "simultaneous"
        }
        Project project = task.getProject();
        long active = taskRepository.countActiveTasks(project.getId(), resource.getId(),
                TaskStatus.COMPLETED, task.getId() == null ? -1L : task.getId());
        if (active >= maxActiveTasks) {
            throw new ResourceOverAllocatedException(resource.getName(), project.getName(), maxActiveTasks);
        }
    }

    private Task find(Long id) {
        return taskRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Task", id));
    }
}
