package com.ekipakis.workspace.dto;

import com.ekipakis.workspace.entity.WorkspaceRole;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateMemberRoleRequest {

    @NotNull(
            message = "Yeni rol belirtilmelidir."
    )
    private WorkspaceRole role;
}