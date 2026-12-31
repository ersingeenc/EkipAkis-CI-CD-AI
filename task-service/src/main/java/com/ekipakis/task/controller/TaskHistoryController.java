package com.ekipakis.task.controller;

import com.ekipakis.task.entity.TaskHistory;
import com.ekipakis.task.service.TaskHistoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks/{taskId}/history")
public class TaskHistoryController {

    private final TaskHistoryService historyService;

    public TaskHistoryController(
            TaskHistoryService historyService) {

        this.historyService = historyService;
    }

    @GetMapping
    public ResponseEntity<List<TaskHistory>> getHistory(
            @PathVariable Long taskId) {

        return ResponseEntity.ok(
                historyService.getTaskHistory(
                        taskId
                )
        );
    }
}