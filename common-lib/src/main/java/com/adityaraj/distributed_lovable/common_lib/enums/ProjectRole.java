package com.adityaraj.distributed_lovable.common_lib.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Set;

import static com.adityaraj.distributed_lovable.common_lib.enums.ProjectPermission.*;

@RequiredArgsConstructor
@Getter
public enum ProjectRole {
    EDITOR(VIEW, VIEW_MEMBERS, EDIT, DELETE),
    OWNER(VIEW, VIEW_MEMBERS, MANAGE_MEMBERS, EDIT, DELETE),
    VIEWER(VIEW, VIEW_MEMBERS);

    ProjectRole(ProjectPermission... permissions) {
        this.permissions = Set.of(permissions);
    }

    private final Set<ProjectPermission> permissions;
}
