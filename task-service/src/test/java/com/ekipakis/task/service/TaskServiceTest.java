package com.ekipakis.task.service;

import com.ekipakis.task.client.WorkspaceClient;
import com.ekipakis.task.dto.CreateTaskRequest;
import com.ekipakis.task.entity.Task;
import com.ekipakis.task.enums.TaskPriority;
import com.ekipakis.task.enums.TaskStatus;
import com.ekipakis.task.exception.BusinessException;
import com.ekipakis.task.exception.ResourceNotFoundException;
import com.ekipakis.task.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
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
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private WorkspaceClient workspaceClient;

    @Mock
    private TaskHistoryService historyService;

    @InjectMocks
    private TaskService taskService;

    private CreateTaskRequest request;

    @BeforeEach
    void hazirlik() {
        request = new CreateTaskRequest();
        request.setTitle("Görev");
        request.setDescription("Açıklama");
        request.setWorkspaceId(1L);
        request.setAssignedUserId(2L);
        request.setPriority(TaskPriority.HIGH);
    }

    @Test
    void uyeGorevOlusturur() {
        when(workspaceClient.isMember(1L, 3L)).thenReturn(true);
        when(workspaceClient.isMember(1L, 2L)).thenReturn(true);

        Task savedTask = new Task();
        when(taskRepository.save(any(Task.class))).thenReturn(savedTask);

        Task result = taskService.create(request, 3L, "UYE");

        ArgumentCaptor<Task> taskCaptor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(taskCaptor.capture());
        Task kaydedilenGorev = taskCaptor.getValue();

        assertEquals(savedTask, result);
        assertEquals("Görev", kaydedilenGorev.getTitle());
        assertEquals(1L, kaydedilenGorev.getWorkspaceId());
        assertEquals(2L, kaydedilenGorev.getAssignedUserId());
        assertEquals(3L, kaydedilenGorev.getCreatedByUserId());
        assertEquals(TaskPriority.HIGH, kaydedilenGorev.getPriority());
        assertEquals(TaskStatus.TODO, kaydedilenGorev.getStatus());
    }

    @Test
    void uyeOlmayanGorevOlusturamaz() {
        when(workspaceClient.isMember(1L, 3L)).thenReturn(false);

        assertThrows(BusinessException.class, () -> taskService.create(request, 3L, "UYE"));

        verify(taskRepository, never()).save(any(Task.class));
        verify(workspaceClient, never()).isMember(1L, 2L);
    }

    @Test
    void atananKullaniciUyeDegilseGorevOlusturulmaz() {
        when(workspaceClient.isMember(1L, 3L)).thenReturn(true);
        when(workspaceClient.isMember(1L, 2L)).thenReturn(false);

        assertThrows(BusinessException.class, () -> taskService.create(request, 3L, "UYE"));

        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void yoneticininUyelikKontroluAtlanir() {
        when(workspaceClient.isMember(1L, 2L)).thenReturn(true);
        when(taskRepository.save(any(Task.class))).thenReturn(new Task());

        Task result = taskService.create(request, 3L, "YONETICI");

        assertNotNull(result);
        verify(workspaceClient, never()).isMember(1L, 3L);
    }

    @Test
    void bulunamayanGorevHataVerir() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> taskService.getById(99L));
    }

    @Test
    void sifirGunIcinHataVerilir() {
        assertThrows(BusinessException.class, () -> taskService.getUpcomingTasks(0));

        verifyNoInteractions(taskRepository);
    }

    @Test
    void uyeBaskasininGoreviniGuncelleyemez() {
        Task task = new Task();
        task.setId(10L);
        task.setAssignedUserId(2L);
        task.setStatus(TaskStatus.TODO);
        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));

        assertThrows(BusinessException.class,
                () -> taskService.updateStatus(10L, TaskStatus.DONE, 3L, "UYE"));

        verify(taskRepository, never()).save(any(Task.class));
        verifyNoInteractions(historyService);
    }

    @Test
    void durumDegisikligiGecmiseKaydedilir() {
        Task task = new Task();
        task.setId(10L);
        task.setAssignedUserId(2L);
        task.setStatus(TaskStatus.TODO);
        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
        when(taskRepository.save(task)).thenReturn(task);

        Task result = taskService.updateStatus(10L, TaskStatus.DONE, 2L, "UYE");

        assertEquals(TaskStatus.DONE, result.getStatus());
        verify(historyService).createHistory(10L, 2L, TaskStatus.TODO, TaskStatus.DONE);
    }
}
