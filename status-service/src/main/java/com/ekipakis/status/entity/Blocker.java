package com.ekipakis.status.entity;

import com.ekipakis.status.enums.BlockerPriority;
import com.ekipakis.status.enums.BlockerStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "blockers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Blocker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long workspaceId;

    @Column(nullable = false)
    private Long userId;

    /*
     * Blocker belirli bir task ile ilgiliyse
     * taskId tutulabilir.
     */
    private Long taskId;

    @Column(nullable = false)
    private String title;

    @Column(
            nullable = false,
            length = 1500
    )
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BlockerPriority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BlockerStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime resolvedAt;

    @PrePersist
    public void prePersist() {

        createdAt = LocalDateTime.now();

        if (priority == null) {
            priority = BlockerPriority.ORTA;
        }

        if (status == null) {
            status = BlockerStatus.ACIK;
        }
    }
}