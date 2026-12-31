
package com.ekipakis.task.service;

import com.ekipakis.task.client.WorkspaceClient;
import com.ekipakis.task.dto.CreateTaskRequest;
import com.ekipakis.task.entity.Task;
import com.ekipakis.task.enums.TaskStatus;
import com.ekipakis.task.exception.BusinessException;
import com.ekipakis.task.exception.ResourceNotFoundException;
import com.ekipakis.task.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final WorkspaceClient workspaceClient;
    private final TaskHistoryService historyService;

    public TaskService(
            TaskRepository taskRepository,
            WorkspaceClient workspaceClient,
            TaskHistoryService historyService) {

        this.taskRepository = taskRepository;
        this.workspaceClient = workspaceClient;
        this.historyService = historyService;
    }

    public Task create(
            CreateTaskRequest request,
            Long creatorUserId,
            String creatorRole) {

        /*
         * Yönetici dışında görevi oluşturan kişi
         * workspace üyesi olmak zorunda.
         */
        if (!"YONETICI".equals(creatorRole)) {

            boolean creatorMember =
                    workspaceClient.isMember(
                            request.getWorkspaceId(),
                            creatorUserId
                    );

            if (!creatorMember) {

                throw new BusinessException(
                        "Üyesi olmadığınız workspace'te görev oluşturamazsınız."
                );
            }
        }

        /*
         * Görev atanacak kişi workspace
         * üyesi olmak zorunda.
         */
        boolean assignedMember =
                workspaceClient.isMember(
                        request.getWorkspaceId(),
                        request.getAssignedUserId()
                );

        if (!assignedMember) {

            throw new BusinessException(
                    "Görev atanacak kullanıcı bu workspace'in üyesi değil."
            );
        }

        Task task =
                Task.builder()
                        .title(
                                request.getTitle()
                        )
                        .description(
                                request.getDescription()
                        )
                        .workspaceId(
                                request.getWorkspaceId()
                        )
                        .assignedUserId(
                                request.getAssignedUserId()
                        )
                        .createdByUserId(
                                creatorUserId
                        )
                        .priority(
                                request.getPriority()
                        )
                        .deadline(
                                request.getDeadline()
                        )
                        .status(
                                TaskStatus.TODO
                        )
                        .build();

        return taskRepository.save(task);
    }

    public List<Task> getAll() {

        return taskRepository.findAll();
    }

    public Task getById(Long id) {

        return taskRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Görev bulunamadı."
                        )
                );
    }

    public List<Task> getByWorkspace(
            Long workspaceId) {

        return taskRepository
                .findByWorkspaceId(
                        workspaceId
                );
    }

    public List<Task> getByUser(
            Long userId) {

        return taskRepository
                .findByAssignedUserId(
                        userId
                );
    }

    public List<Task> getUserTasksInWorkspace(
            Long workspaceId,
            Long userId) {

        return taskRepository
                .findByWorkspaceIdAndAssignedUserId(
                        workspaceId,
                        userId
                );
    }

    public List<Task> getWorkspaceTasksByStatus(
            Long workspaceId,
            TaskStatus status) {

        return taskRepository
                .findByWorkspaceIdAndStatus(
                        workspaceId,
                        status
                );
    }

    public List<Task> getUserTasksByStatus(
            Long userId,
            TaskStatus status) {

        return taskRepository
                .findByAssignedUserIdAndStatus(
                        userId,
                        status
                );
    }

    public List<Task> getUpcomingTasks(
            int days) {

        if (days < 1) {

            throw new BusinessException(
                    "Gün sayısı en az 1 olmalıdır."
            );
        }

        LocalDate today =
                LocalDate.now();

        LocalDate end =
                today.plusDays(days);

        return taskRepository
                .findByDeadlineBetween(
                        today,
                        end
                );
    }

    public Task updateStatus(
            Long id,
            TaskStatus newStatus,
            Long userId,
            String role) {

        Task task =
                getById(id);

        /*
         * Normal üye sadece kendisine
         * atanmış görevin durumunu değiştirebilir.
         */
        if ("UYE".equals(role)
                && !task
                .getAssignedUserId()
                .equals(userId)) {

            throw new BusinessException(
                    "Sadece kendi görevinizin durumunu değiştirebilirsiniz."
            );
        }

        TaskStatus oldStatus =
                task.getStatus();

        task.setStatus(
                newStatus
        );

        Task savedTask =
                taskRepository.save(
                        task
                );

        historyService.createHistory(
                task.getId(),
                userId,
                oldStatus,
                newStatus
        );

        return savedTask;
    }

    public void delete(Long id) {

        Task task =
                getById(id);

        taskRepository.delete(
                task
        );
    }
}