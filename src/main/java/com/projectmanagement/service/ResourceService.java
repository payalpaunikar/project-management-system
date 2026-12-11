package com.projectmanagement.service;

import com.projectmanagement.dto.request.ResourceRequest;
import com.projectmanagement.dto.response.PageResponse;
import com.projectmanagement.dto.response.ResourceResponse;
import com.projectmanagement.dto.response.TaskResponse;
import com.projectmanagement.entity.Project;
import com.projectmanagement.entity.Resource;
import com.projectmanagement.enums.ResourceStatus;
import com.projectmanagement.exception.DuplicateResourceException;
import com.projectmanagement.exception.InvalidOperationException;
import com.projectmanagement.exception.ResourceNotFoundException;
import com.projectmanagement.mapper.EntityMapper;
import com.projectmanagement.repository.ResourceRepository;
import com.projectmanagement.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResourceService {

    private final ResourceRepository resourceRepository;
    private final TaskRepository taskRepository;

    @Transactional(rollbackFor = Exception.class)
    public ResourceResponse create(ResourceRequest req) {
        if (resourceRepository.existsByEmail(req.email())) {
            throw new DuplicateResourceException("Resource already exists with email: " + req.email());
        }
        Resource r = new Resource();
        apply(r, req);
        Resource saved = resourceRepository.save(r);
        log.info("Resource created id={}", saved.getId());
        return EntityMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<ResourceResponse> getAll(ResourceStatus status, Pageable pageable) {
        Page<Resource> page = status == null
                ? resourceRepository.findAll(pageable)
                : resourceRepository.findByStatus(status, pageable);
        return PageResponse.from(page.map(EntityMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public ResourceResponse getById(Long id) {
        return EntityMapper.toResponse(find(id));
    }

    @Transactional(rollbackFor = Exception.class)
    public ResourceResponse update(Long id, ResourceRequest req) {
        Resource r = find(id);
        if (resourceRepository.existsByEmailAndIdNot(req.email(), id)) {
            throw new DuplicateResourceException("Another resource already uses email: " + req.email());
        }
        apply(r, req);
        log.info("Resource updated id={}", id);
        return EntityMapper.toResponse(r);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Resource r = find(id);
        if (taskRepository.existsByAssignedResourceId(id)) {
            throw new InvalidOperationException("Resource is assigned to tasks. Unassign them before deleting.");
        }
        // remove from project teams (owning side of the join table is Project)
        for (Project p : new ArrayList<>(r.getProjects())) {
            p.getResources().removeIf(x -> x.getId().equals(id));
        }
        resourceRepository.delete(r);
        log.info("Resource deleted id={}", id);
    }

    /** Tracking: which tasks is this resource working on? */
    @Transactional(readOnly = true)
    public PageResponse<TaskResponse> getTasks(Long resourceId, Pageable pageable) {
        find(resourceId);
        return PageResponse.from(taskRepository.findByAssignedResourceId(resourceId, pageable)
                .map(EntityMapper::toResponse));
    }

    private Resource find(Long id) {
        return resourceRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Resource", id));
    }

    private void apply(Resource r, ResourceRequest req) {
        r.setName(req.name());
        r.setEmail(req.email());
        r.setDesignation(req.designation());
        r.setStatus(req.status());
    }
}

