package com.ekipakis.task.controller;

import com.ekipakis.task.dto.CreateTaskRequest;
import com.ekipakis.task.dto.UpdateTaskStatusRequest;
import com.ekipakis.task.entity.Task;
import com.ekipakis.task.enums.TaskStatus;
import com.ekipakis.task.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(
            TaskService taskService) {

        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<Task> create(
            @RequestHeader("X-User-Id")
            Long userId,

            @RequestHeader("X-User-Role")
            String role,

            @Valid
            @RequestBody
            CreateTaskRequest request) {

        return ResponseEntity.ok(
                taskService.create(
                        request,
                        userId,
                        role
                )
        );
    }

    @GetMapping
    public ResponseEntity<List<Task>> getAll() {

        return ResponseEntity.ok(
                taskService.getAll()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                taskService.getById(id)
        );
    }

    @GetMapping("/workspace/{workspaceId}")
    public ResponseEntity<List<Task>> getByWorkspace(
            @PathVariable Long workspaceId) {

        return ResponseEntity.ok(
                taskService.getByWorkspace(
                        workspaceId
                )
        );
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Task>> getByUser(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                taskService.getByUser(
                        userId
                )
        );
    }

    @GetMapping(
            "/workspace/{workspaceId}/user/{userId}"
    )
    public ResponseEntity<List<Task>>
    getUserTasksInWorkspace(
            @PathVariable Long workspaceId,
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                taskService
                        .getUserTasksInWorkspace(
                                workspaceId,
                                userId
                        )
        );
    }

    @GetMapping(
            "/workspace/{workspaceId}/status/{status}"
    )
    public ResponseEntity<List<Task>>
    getWorkspaceTasksByStatus(
            @PathVariable Long workspaceId,
            @PathVariable TaskStatus status) {

        return ResponseEntity.ok(
                taskService
                        .getWorkspaceTasksByStatus(
                                workspaceId,
                                status
                        )
        );
    }

    @GetMapping(
            "/user/{userId}/status/{status}"
    )
    public ResponseEntity<List<Task>>
    getUserTasksByStatus(
            @PathVariable Long userId,
            @PathVariable TaskStatus status) {

        return ResponseEntity.ok(
                taskService
                        .getUserTasksByStatus(
                                userId,
                                status
                        )
        );
    }

    @GetMapping("/deadline/upcoming")
    public ResponseEntity<List<Task>>
    getUpcomingTasks(
            @RequestParam(
                    defaultValue = "7"
            )
            int days) {

        return ResponseEntity.ok(
                taskService
                        .getUpcomingTasks(days)
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Task> updateStatus(
            @PathVariable Long id,

            @RequestHeader("X-User-Id")
            Long userId,

            @RequestHeader("X-User-Role")
            String role,

            @Valid
            @RequestBody
            UpdateTaskStatusRequest request) {

        return ResponseEntity.ok(
                taskService.updateStatus(
                        id,
                        request.getStatus(),
                        userId,
                        role
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id) {

        taskService.delete(id);

        return ResponseEntity
                .noContent()
                .build();
    }
}