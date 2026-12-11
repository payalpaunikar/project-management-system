package com.projectmanagement.repository;

import com.projectmanagement.entity.Task;
import com.projectmanagement.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskRepository extends JpaRepository<Task, Long> {

    @EntityGraph(attributePaths = "assignedResource")
    Page<Task> findByProjectId(Long projectId, Pageable pageable);

    @EntityGraph(attributePaths = "assignedResource")
    Page<Task> findByProjectIdAndStatus(Long projectId, TaskStatus status, Pageable pageable);

    @EntityGraph(attributePaths = "assignedResource")
    Page<Task> findByAssignedResourceId(Long resourceId, Pageable pageable);

    boolean existsByAssignedResourceId(Long resourceId);

    boolean existsByProjectIdAndAssignedResourceId(Long projectId, Long resourceId);

    /**
     * Number of "active" (not COMPLETED) tasks the resource holds in a project,
     * ignoring the task that is currently being edited.
     */
    @Query("""
            select count(t) from Task t
            where t.project.id = :projectId
              and t.assignedResource.id = :resourceId
              and t.status <> :excludedStatus
              and t.id <> :excludeTaskId
            """)
    long countActiveTasks(@Param("projectId") Long projectId,
                          @Param("resourceId") Long resourceId,
                          @Param("excludedStatus") TaskStatus excludedStatus,
                          @Param("excludeTaskId") Long excludeTaskId);
}

