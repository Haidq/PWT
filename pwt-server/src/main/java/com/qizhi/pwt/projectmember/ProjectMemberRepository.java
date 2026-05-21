package com.qizhi.pwt.projectmember;

import com.qizhi.pwt.projectmember.model.ProjectMember;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {

    @EntityGraph(attributePaths = {"project", "user"})
    List<ProjectMember> findByProjectId(Long projectId);

    @EntityGraph(attributePaths = {"project", "user"})
    Optional<ProjectMember> findByProjectIdAndUserId(Long projectId, Long userId);

    @EntityGraph(attributePaths = {"project", "user"})
    List<ProjectMember> findByUserId(Long userId);

    void deleteByProjectIdAndUserId(Long projectId, Long userId);

    long countByProjectIdAndRoleInProject(Long projectId, String roleInProject);

    long countByUserId(Long userId);

    boolean existsByProjectIdAndUserId(Long projectId, Long userId);
}
