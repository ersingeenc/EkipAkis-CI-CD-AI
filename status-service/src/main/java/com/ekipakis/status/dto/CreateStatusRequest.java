package com.ekipakis.status.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateStatusRequest {

    @NotNull(message = "Workspace ID boş bırakılamaz.")
    @Positive(message = "Workspace ID pozitif olmalıdır.")
    private Long workspaceId;

    @NotBlank(message = "Dün yapılan çalışma boş bırakılamaz.")
    @Size(
            max = 1000,
            message = "Dün yapılan çalışma en fazla 1000 karakter olabilir."
    )
    private String yesterday;

    @NotBlank(message = "Bugünkü çalışma boş bırakılamaz.")
    @Size(
            max = 1000,
            message = "Bugünkü çalışma en fazla 1000 karakter olabilir."
    )
    private String today;
}