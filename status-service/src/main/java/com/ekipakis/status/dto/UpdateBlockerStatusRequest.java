package com.ekipakis.status.dto;

import com.ekipakis.status.enums.BlockerStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateBlockerStatusRequest {

    @NotNull(
            message = "Blocker durumu belirtilmelidir."
    )
    private BlockerStatus status;
}