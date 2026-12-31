package com.ekipakis.task.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateTaskCommentRequest {

    @NotBlank(
            message = "Yorum boş bırakılamaz."
    )
    @Size(
            max = 1000,
            message = "Yorum en fazla 1000 karakter olabilir."
    )
    private String content;
}