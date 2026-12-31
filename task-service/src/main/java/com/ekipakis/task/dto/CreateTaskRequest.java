package com.ekipakis.task.dto;

import com.ekipakis.task.enums.TaskPriority;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class CreateTaskRequest {

    @NotBlank(message = "Görev başlığı boş bırakılamaz.")
    @Size(
            min = 2,
            max = 150,
            message = "Görev başlığı 2 ile 150 karakter arasında olmalıdır."
    )
    private String title;

    @Size(
            max = 1000,
            message = "Açıklama en fazla 1000 karakter olabilir."
    )
    private String description;

    @NotNull(message = "Workspace ID boş bırakılamaz.")
    @Positive(message = "Workspace ID pozitif olmalıdır.")
    private Long workspaceId;

    @NotNull(message = "Görevin atanacağı kullanıcı belirtilmelidir.")
    @Positive(message = "Kullanıcı ID pozitif olmalıdır.")
    private Long assignedUserId;

    private TaskPriority priority;

    @FutureOrPresent(
            message = "Deadline geçmiş bir tarih olamaz."
    )
    private LocalDate deadline;
}