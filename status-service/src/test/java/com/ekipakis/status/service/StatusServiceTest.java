package com.ekipakis.status.service;

import com.ekipakis.status.client.WorkspaceClient;
import com.ekipakis.status.dto.CreateStatusRequest;
import com.ekipakis.status.entity.WorkStatus;
import com.ekipakis.status.exception.AuthorizationException;
import com.ekipakis.status.repository.WorkStatusRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatusServiceTest {

    @Mock
    private WorkStatusRepository statusRepository;

    @Mock
    private WorkspaceClient workspaceClient;

    @InjectMocks
    private StatusService statusService;

    private CreateStatusRequest request;

    @BeforeEach
    void hazirlik() {
        request = new CreateStatusRequest();
        request.setWorkspaceId(1L);
        request.setYesterday("Dün");
        request.setToday("Bugün");
    }

    @Test
    void uyeYeniDurumOlusturur() {
        when(workspaceClient.isMember(1L, 2L)).thenReturn(true);
        when(statusRepository.findByWorkspaceIdAndUserIdAndStatusDate(
                eq(1L), eq(2L), any(LocalDate.class))).thenReturn(Optional.empty());
        when(statusRepository.save(any(WorkStatus.class))).thenReturn(new WorkStatus());

        statusService.create(request, 2L, "UYE");

        ArgumentCaptor<WorkStatus> captor = ArgumentCaptor.forClass(WorkStatus.class);
        verify(statusRepository).save(captor.capture());
        WorkStatus status = captor.getValue();

        assertEquals(2L, status.getUserId());
        assertEquals("Bugün", status.getToday());
        assertNotNull(status.getStatusDate());
    }

    @Test
    void ayniGununDurumuGuncellenir() {
        WorkStatus existingStatus = new WorkStatus();
        existingStatus.setId(7L);
        existingStatus.setToday("Eski");

        when(workspaceClient.isMember(1L, 2L)).thenReturn(true);
        when(statusRepository.findByWorkspaceIdAndUserIdAndStatusDate(
                eq(1L), eq(2L), any(LocalDate.class))).thenReturn(Optional.of(existingStatus));
        when(statusRepository.save(existingStatus)).thenReturn(existingStatus);

        WorkStatus result = statusService.create(request, 2L, "UYE");

        assertEquals(7L, result.getId());
        assertEquals("Bugün", result.getToday());
        assertEquals("Dün", result.getYesterday());
        verify(statusRepository).save(existingStatus);
    }

    @Test
    void uyeOlmayanDurumOlusturamaz() {
        when(workspaceClient.isMember(1L, 2L)).thenReturn(false);

        assertThrows(AuthorizationException.class, () -> statusService.create(request, 2L, "UYE"));
        verifyNoInteractions(statusRepository);
    }

    @Test
    void uyeBaskaKullanicininGecmisiniGoremez() {
        assertThrows(AuthorizationException.class, () -> statusService.getByUser(3L, 2L, "UYE"));
        verifyNoInteractions(statusRepository);
    }

    @Test
    void yoneticiTumDurumlariGorebilir() {
        statusService.getAll("YONETICI");

        verify(statusRepository).findAll();
    }

    @Test
    void uyeTumDurumlariGoremez() {
        assertThrows(AuthorizationException.class, () -> statusService.getAll("UYE"));
        verifyNoInteractions(statusRepository);
    }
}
