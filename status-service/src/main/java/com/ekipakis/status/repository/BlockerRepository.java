package com.ekipakis.status.repository;

import com.ekipakis.status.entity.Blocker;
import com.ekipakis.status.enums.BlockerStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BlockerRepository
        extends JpaRepository<Blocker, Long> {

    List<Blocker>
    findByWorkspaceIdOrderByCreatedAtDesc(
            Long workspaceId
    );

    List<Blocker>
    findByUserIdOrderByCreatedAtDesc(
            Long userId
    );

    List<Blocker>
    findByWorkspaceIdAndStatusOrderByCreatedAtDesc(
            Long workspaceId,
            BlockerStatus status
    );
}