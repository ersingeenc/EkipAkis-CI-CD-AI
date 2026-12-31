package com.ekipakis.workspace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateWorkspaceRequest {

    @NotBlank(message = "Workspace adı boş bırakılamaz.")
    @Size(
            min = 2,
            max = 100,
            message = "Workspace adı 2 ile 100 karakter arasında olmalıdır."
    )
    private String name;

    @Size(
            max = 500,
            message = "Açıklama en fazla 500 karakter olabilir."
    )
    private String description;

    @NotNull(message = "Workspace sahibi belirtilmelidir.")
    @Positive(message = "Kullanıcı ID pozitif olmalıdır.")
    private Long ownerId;
}