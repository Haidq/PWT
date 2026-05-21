package com.qizhi.pwt.project;

import com.qizhi.pwt.project.model.Project;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    @EntityGraph(attributePaths = {"pmUser", "members"})
    List<Project> findAllByOrderByCreatedAtDesc();

    boolean existsByCode(String code);

    @EntityGraph(attributePaths = "pmUser")
    List<Project> findByPmUserIdAndStatus(Long pmUserId, String status);

    @EntityGraph(attributePaths = "pmUser")
    List<Project> findByMembers_Id(Long userId);

    long countByPmUserIdAndStatus(Long pmUserId, String status);

    long countByStatus(String status);
}
