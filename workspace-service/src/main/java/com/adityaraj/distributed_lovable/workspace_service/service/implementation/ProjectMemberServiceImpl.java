package com.adityaraj.distributed_lovable.workspace_service.service.implementation;

import com.adityaraj.distributed_lovable.common_lib.dto.AppUserDto;
import com.adityaraj.distributed_lovable.common_lib.error.AppResourceNotFoundException;
import com.adityaraj.distributed_lovable.common_lib.security.AuthUtil;
import com.adityaraj.distributed_lovable.workspace_service.client.AccountClient;
import com.adityaraj.distributed_lovable.workspace_service.dto.member.InviteMemberRequest;
import com.adityaraj.distributed_lovable.workspace_service.dto.member.MemberResponse;
import com.adityaraj.distributed_lovable.workspace_service.dto.member.UpdateMemberRoleRequest;
import com.adityaraj.distributed_lovable.workspace_service.entity.Project;
import com.adityaraj.distributed_lovable.workspace_service.entity.ProjectMember;
import com.adityaraj.distributed_lovable.workspace_service.entity.ProjectMemberId;
import com.adityaraj.distributed_lovable.workspace_service.mapper.ProjectMemberMapper;
import com.adityaraj.distributed_lovable.workspace_service.repository.ProjectMemberRepository;
import com.adityaraj.distributed_lovable.workspace_service.repository.ProjectRepository;
import com.adityaraj.distributed_lovable.workspace_service.service.contract.ProjectMemberService;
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
public class  ProjectMemberServiceImpl implements ProjectMemberService {
    // =====================================================================================================================
    ProjectMemberRepository projectMemberRepository;
    ProjectRepository projectRepository;
    ProjectMemberMapper projectMemberMapper;
    AccountClient accountClient;
    AuthUtil authUtil;
    // =====================================================================================================================

    @Override
    @PreAuthorize("@security.canViewMembers(#projectId)")
    public List<MemberResponse> getProjectMembers(Long projectId) {
        Long userId = authUtil.getCurrentUserId();
        ensureAccessibleProject(projectId, userId);
        return projectMemberRepository.findByIdProjectId(projectId)
                .stream()
                .map(projectMemberMapper::toProjectMemberResponseFromProjectMember)
                .toList();
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    @Override
    @PreAuthorize("@security.canManageMembers(#projectId)")
    public MemberResponse inviteMember(Long projectId, InviteMemberRequest request) {
        Long userId = authUtil.getCurrentUserId();
        Project project = ensureAccessibleProject(projectId, userId);
        AppUserDto invitee = accountClient.getUserByEmail(request.username()).orElseThrow(
                () -> new AppResourceNotFoundException("User", "username", request.username())
        );
        if(invitee.id().equals(userId)) throw new RuntimeException("You cannot invite yourself");
        ProjectMemberId invitedMemberId = new ProjectMemberId(projectId, invitee.id());
        if(projectMemberRepository.existsById(invitedMemberId))
            throw new RuntimeException("You have already invited this member");
        ProjectMember projectMember = ProjectMember.builder()
                 .id(invitedMemberId)
                 .project(project)
                 .projectRole(request.role())
                 .invitedAt(Instant.now())
                 .build();
        ProjectMember savedProjectMember = projectMemberRepository.save(projectMember);
        return projectMemberMapper.toProjectMemberResponseFromProjectMember(savedProjectMember);
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    @Override
    @PreAuthorize("@security.canManageMembers(#projectId)")
    public MemberResponse updateMemberRole(Long projectId, Long memberId, UpdateMemberRoleRequest request) {
        Long userId = authUtil.getCurrentUserId();
        Project project = ensureAccessibleProject(projectId, userId);

        ProjectMemberId projectMemberId = new ProjectMemberId(projectId, memberId);
        ProjectMember projectMember = projectMemberRepository.findById(projectMemberId).orElseThrow();
        projectMember.setProjectRole(request.role());
        ProjectMember savedProjectMember = projectMemberRepository.save(projectMember);
        return projectMemberMapper.toProjectMemberResponseFromProjectMember(savedProjectMember);
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    @Override
    @PreAuthorize("@security.canManageMembers(#projectId)")
    public void removeProjectMember(Long projectId, Long memberId) {
        Long userId = authUtil.getCurrentUserId();
        // TODO : Checking for membership is not enough , we need to check if the user is the owner or not
        Project project = ensureAccessibleProject(projectId, userId);

        ProjectMemberId projectMemberId = new ProjectMemberId(projectId, memberId);
        if(!projectMemberRepository.existsById(projectMemberId)) throw new RuntimeException("This member does not exist");
        projectMemberRepository.deleteById(projectMemberId);
    }
    /*-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    -x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-*/
    // Internal functions :
    private Project ensureAccessibleProject(Long id, Long userId) {
        return projectRepository.findAccessibleProjectById(id, userId).orElseThrow();
    }

    // =====================================================================================================================
}
