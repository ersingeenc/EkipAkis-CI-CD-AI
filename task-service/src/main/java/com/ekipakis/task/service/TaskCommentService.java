package com.ekipakis.task.service;

import com.ekipakis.task.client.WorkspaceClient;
import com.ekipakis.task.dto.CreateTaskCommentRequest;
import com.ekipakis.task.entity.Task;
import com.ekipakis.task.entity.TaskComment;
import com.ekipakis.task.exception.BusinessException;
import com.ekipakis.task.exception.ResourceNotFoundException;
import com.ekipakis.task.repository.TaskCommentRepository;
import com.ekipakis.task.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskCommentService {

    private final TaskCommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final WorkspaceClient workspaceClient;

    public TaskCommentService(
            TaskCommentRepository commentRepository,
            TaskRepository taskRepository,
            WorkspaceClient workspaceClient) {

        this.commentRepository = commentRepository;
        this.taskRepository = taskRepository;
        this.workspaceClient = workspaceClient;
    }

    public TaskComment create(
            Long taskId,
            Long userId,
            String role,
            CreateTaskCommentRequest request) {

        Task task =
                taskRepository
                        .findById(taskId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Görev bulunamadı."
                                )
                        );

        /*
         * Yönetici bütün workspace'lerde
         * işlem yapabilir.
         */
        if (!"YONETICI".equals(role)) {

            boolean member =
                    workspaceClient.isMember(
                            task.getWorkspaceId(),
                            userId
                    );

            if (!member) {

                throw new BusinessException(
                        "Bu göreve yorum yapmak için workspace üyesi olmalısınız."
                );
            }
        }

        TaskComment comment =
                TaskComment.builder()
                        .taskId(taskId)
                        .userId(userId)
                        .content(
                                request.getContent()
                        )
                        .build();

        return commentRepository.save(
                comment
        );
    }

    public List<TaskComment> getComments(
            Long taskId) {

        if (!taskRepository.existsById(taskId)) {

            throw new ResourceNotFoundException(
                    "Görev bulunamadı."
            );
        }

        return commentRepository
                .findByTaskIdOrderByCreatedAtAsc(
                        taskId
                );
    }
}