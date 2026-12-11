package com.projectmanagement.service;


import com.projectmanagement.dto.request.ProjectRequest;
import com.projectmanagement.dto.response.PageResponse;
import com.projectmanagement.dto.response.ProjectResponse;
import com.projectmanagement.entity.Project;
import com.projectmanagement.entity.Resource;
import com.projectmanagement.exception.InvalidOperationException;
import com.projectmanagement.exception.ResourceNotFoundException;
import com.projectmanagement.mapper.EntityMapper;
import com.projectmanagement.repository.ProjectRepository;
import com.projectmanagement.repository.ResourceRepository;
import com.projectmanagement.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ResourceRepository resourceRepository;
    private final TaskRepository taskRepository;

    @Transactional(rollbackFor = Exception.class)
    public ProjectResponse create(ProjectRequest req) {
        validateDates(req);
        Project p = new Project();
        apply(p, req);
        Project saved = projectRepository.save(p);
        log.info("Project created id={}", saved.getId());
        return EntityMapper.toResponse(saved, false);
    }

    @Transactional(readOnly = true)
    public PageResponse<ProjectResponse> getAll(Pageable pageable) {
        return PageResponse.from(projectRepository.findAll(pageable).map(p -> EntityMapper.toResponse(p, false)));
    }

    @Transactional(readOnly = true)
    public ProjectResponse getById(Long id) {
        return EntityMapper.toResponse(find(id), true);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProjectResponse update(Long id, ProjectRequest req) {
        validateDates(req);
        Project p = find(id);
        apply(p, req);
        log.info("Project updated id={}", id);
        return EntityMapper.toResponse(p, true);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Project p = find(id);
        projectRepository.delete(p); // cascades to tasks
        log.info("Project deleted id={}", id);
    }

    /** Add a developer to the project team. */
    @Transactional(rollbackFor = Exception.class)
    public ProjectResponse addResource(Long projectId, Long resourceId) {
        Project p = find(projectId);
        Resource r = resourceRepository.findById(resourceId)
                .orElseThrow(() -> new ResourceNotFoundException("Resource", resourceId));
        if (!p.getResources().add(r)) {
            throw new InvalidOperationException("Resource is already part of this project");
        }
        log.info("Resource {} added to project {}", resourceId, projectId);
        return EntityMapper.toResponse(p, true);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProjectResponse removeResource(Long projectId, Long resourceId) {
        Project p = find(projectId);
        if (taskRepository.existsByProjectIdAndAssignedResourceId(projectId, resourceId)) {
            throw new InvalidOperationException("Resource still has tasks in this project. Unassign them first.");
        }
        if (!p.getResources().removeIf(r -> r.getId().equals(resourceId))) {
            throw new ResourceNotFoundException("Resource in project", resourceId);
        }
        log.info("Resource {} removed from project {}", resourceId, projectId);
        return EntityMapper.toResponse(p, true);
    }

    private Project find(Long id) {
        return projectRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Project", id));
    }

    private void apply(Project p, ProjectRequest req) {
        p.setName(req.name());
        p.setDescription(req.description());
        p.setStartDate(req.startDate());
        p.setEndDate(req.endDate());
    }

    private void validateDates(ProjectRequest req) {
        if (req.startDate() != null && req.endDate() != null && req.endDate().isBefore(req.startDate())) {
            throw new InvalidOperationException("End date cannot be before start date");
        }
    }
}
