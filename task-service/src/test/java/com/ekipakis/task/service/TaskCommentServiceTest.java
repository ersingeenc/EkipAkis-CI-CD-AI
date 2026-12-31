package com.ekipakis.task.service;

import com.ekipakis.task.client.WorkspaceClient;
import com.ekipakis.task.dto.CreateTaskCommentRequest;
import com.ekipakis.task.entity.Task;
import com.ekipakis.task.entity.TaskComment;
import com.ekipakis.task.exception.BusinessException;
import com.ekipakis.task.exception.ResourceNotFoundException;
import com.ekipakis.task.repository.TaskCommentRepository;
import com.ekipakis.task.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskCommentServiceTest {

    @Mock
    private TaskCommentRepository commentRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private WorkspaceClient workspaceClient;

    @InjectMocks
    private TaskCommentService commentService;

    @Test
    void uyeGoreveYorumYapabilir() {
        Task task = new Task();
        task.setWorkspaceId(1L);
        when(taskRepository.findById(4L)).thenReturn(Optional.of(task));
        when(workspaceClient.isMember(1L, 2L)).thenReturn(true);
        when(commentRepository.save(any(TaskComment.class))).thenReturn(new TaskComment());

        CreateTaskCommentRequest request = new CreateTaskCommentRequest();
        request.setContent("Yorum");
        commentService.create(4L, 2L, "UYE", request);

        ArgumentCaptor<TaskComment> captor = ArgumentCaptor.forClass(TaskComment.class);
        verify(commentRepository).save(captor.capture());
        TaskComment comment = captor.getValue();

        assertEquals("Yorum", comment.getContent());
        assertEquals(4L, comment.getTaskId());
        assertEquals(2L, comment.getUserId());
    }

    @Test
    void uyeOlmayanYorumYapamaz() {
        Task task = new Task();
        task.setWorkspaceId(1L);
        when(taskRepository.findById(4L)).thenReturn(Optional.of(task));
        when(workspaceClient.isMember(1L, 2L)).thenReturn(false);
        CreateTaskCommentRequest request = new CreateTaskCommentRequest();

        assertThrows(BusinessException.class, () -> commentService.create(4L, 2L, "UYE", request));
        verifyNoInteractions(commentRepository);
    }

    @Test
    void olmayanGoreveYorumYapilamaz() {
        when(taskRepository.findById(4L)).thenReturn(Optional.empty());
        CreateTaskCommentRequest request = new CreateTaskCommentRequest();

        assertThrows(ResourceNotFoundException.class,
                () -> commentService.create(4L, 2L, "UYE", request));
        verifyNoInteractions(workspaceClient, commentRepository);
    }
}
