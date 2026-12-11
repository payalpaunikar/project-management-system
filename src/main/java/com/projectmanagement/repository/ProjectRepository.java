package com.projectmanagement.repository;

import com.projectmanagement.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    /** Is the resource part of this project's team? */
    boolean existsByIdAndResources_Id(Long projectId, Long resourceId);
}

