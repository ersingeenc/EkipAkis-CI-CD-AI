package com.ekipakis.status.service;

import com.ekipakis.status.client.WorkspaceClient;
import com.ekipakis.status.dto.CreateBlockerRequest;
import com.ekipakis.status.entity.Blocker;
import com.ekipakis.status.enums.BlockerPriority;
import com.ekipakis.status.enums.BlockerStatus;
import com.ekipakis.status.exception.AuthorizationException;
import com.ekipakis.status.repository.BlockerRepository;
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
class BlockerServiceTest {

    @Mock
    private BlockerRepository blockerRepository;

    @Mock
    private WorkspaceClient workspaceClient;

    @InjectMocks
    private BlockerService blockerService;

    @Test
    void varsayilanOncelikVeDurumAtanir() {
        CreateBlockerRequest request = new CreateBlockerRequest();
        request.setWorkspaceId(1L);
        request.setTitle("Sorun");
        request.setDescription("Açıklama");

        when(workspaceClient.isMember(1L, 2L)).thenReturn(true);
        when(blockerRepository.save(any(Blocker.class))).thenReturn(new Blocker());
        blockerService.create(request, 2L, "UYE");

        ArgumentCaptor<Blocker> captor = ArgumentCaptor.forClass(Blocker.class);
        verify(blockerRepository).save(captor.capture());
        Blocker blocker = captor.getValue();

        assertEquals(BlockerPriority.ORTA, blocker.getPriority());
        assertEquals(BlockerStatus.ACIK, blocker.getStatus());
    }

    @Test
    void uyeOlmayanBlockerOlusturamaz() {
        CreateBlockerRequest request = new CreateBlockerRequest();
        request.setWorkspaceId(1L);
        when(workspaceClient.isMember(1L, 2L)).thenReturn(false);

        assertThrows(AuthorizationException.class, () -> blockerService.create(request, 2L, "UYE"));
        verifyNoInteractions(blockerRepository);
    }

    @Test
    void cozulduDurumundaCozumTarihiYazilir() {
        Blocker blocker = new Blocker();
        blocker.setId(9L);
        blocker.setWorkspaceId(1L);
        blocker.setUserId(2L);
        blocker.setStatus(BlockerStatus.ACIK);

        when(blockerRepository.findById(9L)).thenReturn(Optional.of(blocker));
        when(workspaceClient.isMember(1L, 2L)).thenReturn(true);
        when(blockerRepository.save(blocker)).thenReturn(blocker);

        Blocker result = blockerService.updateStatus(9L, BlockerStatus.COZULDU, 2L, "UYE");

        assertEquals(BlockerStatus.COZULDU, result.getStatus());
        assertNotNull(result.getResolvedAt());
    }

    @Test
    void uyeBaskasininBlockerKaydiniSilemez() {
        Blocker blocker = new Blocker();
        blocker.setId(9L);
        blocker.setUserId(2L);
        when(blockerRepository.findById(9L)).thenReturn(Optional.of(blocker));

        assertThrows(AuthorizationException.class, () -> blockerService.delete(9L, 3L, "UYE"));
        verify(blockerRepository, never()).delete(any(Blocker.class));
    }
}
