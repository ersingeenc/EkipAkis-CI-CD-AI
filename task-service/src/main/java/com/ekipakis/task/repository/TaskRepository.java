package com.ekipakis.task.repository;

import com.ekipakis.task.entity.Task;
import com.ekipakis.task.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TaskRepository
        extends JpaRepository<Task, Long> {

    List<Task> findByWorkspaceId(
            Long workspaceId
    );

    List<Task> findByAssignedUserId(
            Long assignedUserId
    );

    List<Task> findByWorkspaceIdAndAssignedUserId(
            Long workspaceId,
            Long assignedUserId
    );

    List<Task> findByWorkspaceIdAndStatus(
            Long workspaceId,
            TaskStatus status
    );

    List<Task> findByAssignedUserIdAndStatus(
            Long assignedUserId,
            TaskStatus status
    );

    List<Task> findByDeadlineBetween(
            LocalDate start,
            LocalDate end
    );
}