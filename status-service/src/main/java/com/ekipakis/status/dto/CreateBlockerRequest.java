package com.ekipakis.status.dto;

import com.ekipakis.status.enums.BlockerPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateBlockerRequest {

    @NotNull(
            message = "Workspace ID boş bırakılamaz."
    )
    @Positive(
            message = "Workspace ID pozitif olmalıdır."
    )
    private Long workspaceId;

    @Positive(
            message = "Task ID pozitif olmalıdır."
    )
    private Long taskId;

    @NotBlank(
            message = "Blocker başlığı boş bırakılamaz."
    )
    @Size(
            max = 150,
            message = "Blocker başlığı en fazla 150 karakter olabilir."
    )
    private String title;

    @NotBlank(
            message = "Blocker açıklaması boş bırakılamaz."
    )
    @Size(
            max = 1500,
            message = "Blocker açıklaması en fazla 1500 karakter olabilir."
    )
    private String description;

    private BlockerPriority priority;
}