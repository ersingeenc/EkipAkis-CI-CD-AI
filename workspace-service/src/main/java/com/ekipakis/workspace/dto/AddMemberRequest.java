package com.ekipakis.workspace.dto;

import com.ekipakis.workspace.entity.WorkspaceRole;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddMemberRequest {

    @NotNull(
            message = "Kullanıcı ID boş bırakılamaz."
    )
    @Positive(
            message = "Kullanıcı ID pozitif olmalıdır."
    )
    private Long userId;

    private WorkspaceRole role;
}