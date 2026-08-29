package com.adityaraj.distributed_lovable.workspace_service.repository;

import com.adityaraj.distributed_lovable.common_lib.enums.ProjectRole;
import com.adityaraj.distributed_lovable.workspace_service.entity.ProjectMember;
import com.adityaraj.distributed_lovable.workspace_service.entity.ProjectMemberId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, ProjectMemberId> {
    List<ProjectMember> findByIdProjectId(Long projectId);

    @Query(
            """
            SELECT pm.projectRole FROM ProjectMember pm
            WHERE pm.id.projectId = :projectId
                AND pm.id.userId = :userId
            """
    )
    Optional<ProjectRole> findRoleByProjectIdAndUserId(@Param("projectId") Long projectId,
                                                       @Param("userId") Long userId);


    @Query("""
    SELECT COUNT(pm) FROM ProjectMember pm
    WHERE pm.id.userId = :appUserId AND pm.projectRole = :projectRole
    """)
    int countProjectOwnedByAppUser(@Param("appUserId") Long appUserId,
                                   @Param("projectRole") ProjectRole projectRole);

    default int countProjectsOwnedByAppUser(Long appUserId) {
        return countProjectOwnedByAppUser(appUserId, ProjectRole.OWNER);
    }


}