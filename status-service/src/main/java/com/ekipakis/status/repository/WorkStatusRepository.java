package com.ekipakis.status.repository;

import com.ekipakis.status.entity.WorkStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WorkStatusRepository
        extends JpaRepository<WorkStatus, Long> {

    List<WorkStatus> findByUserIdOrderByStatusDateDesc(
            Long userId
    );

    List<WorkStatus> findByWorkspaceIdOrderByStatusDateDesc(
            Long workspaceId
    );

    List<WorkStatus>
    findByWorkspaceIdAndUserIdOrderByStatusDateDesc(
            Long workspaceId,
            Long userId
    );

    Optional<WorkStatus>
    findByWorkspaceIdAndUserIdAndStatusDate(
            Long workspaceId,
            Long userId,
            LocalDate statusDate
    );

    Optional<WorkStatus>
    findFirstByWorkspaceIdAndUserIdOrderByStatusDateDesc(
            Long workspaceId,
            Long userId
    );
}