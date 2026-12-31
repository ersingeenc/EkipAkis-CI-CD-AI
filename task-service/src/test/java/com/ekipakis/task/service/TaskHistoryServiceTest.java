package com.ekipakis.task.service;

import com.ekipakis.task.entity.TaskHistory;
import com.ekipakis.task.enums.TaskStatus;
import com.ekipakis.task.repository.TaskHistoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class TaskHistoryServiceTest {

    @Mock
    private TaskHistoryRepository historyRepository;

    @InjectMocks
    private TaskHistoryService historyService;

    @Test
    void durumGecmisiKaydedilir() {
        historyService.createHistory(4L, 2L, TaskStatus.TODO, TaskStatus.DONE);

        ArgumentCaptor<TaskHistory> captor = ArgumentCaptor.forClass(TaskHistory.class);
        verify(historyRepository).save(captor.capture());
        TaskHistory history = captor.getValue();

        assertEquals(4L, history.getTaskId());
        assertEquals(2L, history.getChangedByUserId());
        assertEquals(TaskStatus.TODO, history.getOldStatus());
        assertEquals(TaskStatus.DONE, history.getNewStatus());
    }
}
