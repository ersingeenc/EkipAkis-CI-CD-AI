package com.ekipakis.task.dto;

import com.ekipakis.task.enums.TaskStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateTaskStatusRequest {

    @NotNull(message = "Görev durumu belirtilmelidir.")
    private TaskStatus status;
}