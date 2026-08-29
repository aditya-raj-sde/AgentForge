package com.adityaraj.distributed_lovable.workspace_service.mapper;

import com.adityaraj.distributed_lovable.workspace_service.dto.member.MemberResponse;
import com.adityaraj.distributed_lovable.workspace_service.entity.ProjectMember;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProjectMemberMapper {

//    @Mapping(target = "userId", source= "id")
//    @Mapping(target = "projectRole", constant = "OWNER")
//    MemberResponse toProjectMemberResponseFromOwner(AppUser owner);

    @Mapping(target = "userId", source = "id.userId")
    MemberResponse toProjectMemberResponseFromProjectMember(ProjectMember projectMember);
}
