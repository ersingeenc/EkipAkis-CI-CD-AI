package com.ekipakis.task.controller;

import com.ekipakis.task.dto.CreateTaskCommentRequest;
import com.ekipakis.task.entity.TaskComment;
import com.ekipakis.task.service.TaskCommentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks/{taskId}/comments")
public class TaskCommentController {

    private final TaskCommentService commentService;

    public TaskCommentController(
            TaskCommentService commentService) {

        this.commentService = commentService;
    }

    @PostMapping
    public ResponseEntity<TaskComment> create(
            @PathVariable Long taskId,
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader("X-User-Role") String role,
            @Valid
            @RequestBody
            CreateTaskCommentRequest request) {

        return ResponseEntity.ok(
                commentService.create(
                        taskId,
                        userId,
                        role,
                        request
                )
        );
    }

    @GetMapping
    public ResponseEntity<List<TaskComment>> getComments(
            @PathVariable Long taskId) {

        return ResponseEntity.ok(
                commentService.getComments(
                        taskId
                )
        );
    }
}