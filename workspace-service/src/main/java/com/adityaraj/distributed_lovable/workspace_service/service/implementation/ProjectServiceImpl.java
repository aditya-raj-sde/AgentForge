package com.adityaraj.distributed_lovable.workspace_service.service.implementation;

import com.adityaraj.distributed_lovable.common_lib.dto.AppPlanDto;
import com.adityaraj.distributed_lovable.common_lib.enums.ProjectPermission;
import com.adityaraj.distributed_lovable.common_lib.enums.ProjectRole;
import com.adityaraj.distributed_lovable.common_lib.error.AppBadRequestException;
import com.adityaraj.distributed_lovable.common_lib.error.AppResourceNotFoundException;
import com.adityaraj.distributed_lovable.common_lib.security.AuthUtil;
import com.adityaraj.distributed_lovable.workspace_service.client.AccountClient;
import com.adityaraj.distributed_lovable.workspace_service.dto.project.ProjectRequest;
import com.adityaraj.distributed_lovable.workspace_service.dto.project.ProjectResponse;
import com.adityaraj.distributed_lovable.workspace_service.dto.project.ProjectSummaryResponse;
import com.adityaraj.distributed_lovable.workspace_service.entity.Project;
import com.adityaraj.distributed_lovable.workspace_service.entity.ProjectMember;
import com.adityaraj.distributed_lovable.workspace_service.entity.ProjectMemberId;
import com.adityaraj.distributed_lovable.workspace_service.mapper.ProjectMapper;
import com.adityaraj.distributed_lovable.workspace_service.repository.ProjectMemberRepository;
import com.adityaraj.distributed_lovable.workspace_service.repository.ProjectRepository;
import com.adityaraj.distributed_lovable.workspace_service.security.SecurityExpressions;
import com.adityaraj.distributed_lovable.workspace_service.service.contract.ProjectService;
import com.adityaraj.distributed_lovable.workspace_service.service.contract.ProjectTemplateService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;


@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@Transactional
public class ProjectServiceImpl implements ProjectService {
    // =====================================================================================================================
    ProjectRepository projectRepository;
    ProjectMemberRepository projectMemberRepository;
    ProjectMapper projectMapper;
    ProjectTemplateService projectTemplateService;
    AccountClient accountClient;
    SecurityExpressions securityExpressions;
    AuthUtil authUtil;
    // =====================================================================================================================

    @Override
    public ProjectResponse createProject(ProjectRequest request) {
        if(!canCreateNewProject())
            throw new AppBadRequestException("User cannot create a new project with current plan. Upgrade plan please.");
        Long ownerId = authUtil.getCurrentUserId();
         Project project = Project.builder()
                .name(request.name())
                .build();
        Project savedProject = projectRepository.save(project);
        ProjectMemberId projectMemberId = new ProjectMemberId(savedProject.getId(), ownerId);
        ProjectMember projectMember = ProjectMember.builder()
                .id(projectMemberId)
                .project(savedProject)
                .projectRole(ProjectRole.OWNER)
                .invitedAt(Instant.now())
                .acceptedAt(Instant.now())
                .build();
        projectMemberRepository.save(projectMember);
        projectTemplateService.initializeProjectFromTemplate(savedProject.getId());
        return projectMapper.toProjectResponse(savedProject);
    }

    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    @Override
    public List<ProjectSummaryResponse> getUserProjects() {
        Long userId = authUtil.getCurrentUserId();
        var projectWithRoles = projectRepository.findAllAccessibleByUser(userId);
        return projectWithRoles.stream()
                .map(p -> projectMapper.toProjectSummaryResponse(p.getProject(), p.getRole()))
                .toList();
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    @Override
    @PreAuthorize("@security.canViewProject(#id)")
    public ProjectSummaryResponse getUserProjectById(Long id) {
        Long userId = authUtil.getCurrentUserId();
        ProjectRepository.ProjectWithRole projectWithRole = projectRepository.findAccessibleProjectByIdWithRole(id, userId)
                .orElseThrow(() -> new AppBadRequestException("Project not found"));
        return projectMapper.toProjectSummaryResponse(projectWithRole.getProject(), projectWithRole.getRole());
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    @Override
    @PreAuthorize("@security.canEditProject(#id)")
    public ProjectResponse updateProject(Long id, ProjectRequest request) {
        Long userId = authUtil.getCurrentUserId();
        Project project = ensureAccessibleProject(id, userId);
        project.setName(request.name());
        Project savedProject = projectRepository.save(project);
        return projectMapper.toProjectResponse(savedProject);
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    @Override
    @PreAuthorize("@security.canDeleteProject(#id)")
    public void softDelete(Long id) {
        Long userId = authUtil.getCurrentUserId();
        Project project = ensureAccessibleProject(id, userId);
        project.setDeletedAt(Instant.now());
        projectRepository.save(project);
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    @Override
    public boolean hasPermission(Long projectId, ProjectPermission permission) {
        return securityExpressions.hasPermission(projectId, permission);
    }

    /*-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    -x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-*/
    // Internal functions :
    private Project ensureAccessibleProject(Long id, Long userId) {
        return projectRepository.findAccessibleProjectById(id, userId)
                .orElseThrow(() -> new AppResourceNotFoundException("Project", id));
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    private boolean canCreateNewProject() {
        Long userId = authUtil.getCurrentUserId();
        if(userId == null) return false;
        AppPlanDto plan = accountClient.getCurrentSubscribedPlanByUser();
        int maxAllowedProjects = plan.maxProjects();
        int ownerProjectsCount = projectMemberRepository.countProjectsOwnedByAppUser(userId);
        return ownerProjectsCount < maxAllowedProjects;
    }

    // =====================================================================================================================
}
