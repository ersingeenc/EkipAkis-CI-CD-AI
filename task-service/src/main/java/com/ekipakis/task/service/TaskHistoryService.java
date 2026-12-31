package com.ekipakis.task.service;

import com.ekipakis.task.entity.TaskHistory;
import com.ekipakis.task.enums.TaskStatus;
import com.ekipakis.task.repository.TaskHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskHistoryService {

    private final TaskHistoryRepository repository;

    public TaskHistoryService(
            TaskHistoryRepository repository) {

        this.repository = repository;
    }

    public void createHistory(
            Long taskId,
            Long userId,
            TaskStatus oldStatus,
            TaskStatus newStatus) {

        TaskHistory history =
                TaskHistory.builder()
                        .taskId(taskId)
                        .changedByUserId(userId)
                        .oldStatus(oldStatus)
                        .newStatus(newStatus)
                        .build();

        repository.save(history);
    }

    public List<TaskHistory> getTaskHistory(
            Long taskId) {

        return repository
                .findByTaskIdOrderByChangedAtDesc(
                        taskId
                );
    }
}