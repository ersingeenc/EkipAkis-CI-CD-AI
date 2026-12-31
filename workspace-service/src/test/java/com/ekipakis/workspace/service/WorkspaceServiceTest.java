package com.ekipakis.workspace.service;

import com.ekipakis.workspace.dto.AddMemberRequest;
import com.ekipakis.workspace.dto.CreateWorkspaceRequest;
import com.ekipakis.workspace.entity.Workspace;
import com.ekipakis.workspace.entity.WorkspaceMember;
import com.ekipakis.workspace.entity.WorkspaceRole;
import com.ekipakis.workspace.exception.BusinessException;
import com.ekipakis.workspace.exception.ResourceNotFoundException;
import com.ekipakis.workspace.repository.WorkspaceMemberRepository;
import com.ekipakis.workspace.repository.WorkspaceRepository;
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
class WorkspaceServiceTest {

    @Mock
    private WorkspaceRepository workspaceRepository;

    @Mock
    private WorkspaceMemberRepository memberRepository;

    @InjectMocks
    private WorkspaceService workspaceService;

    @Test
    void workspaceSahibiUyeOlarakEklenir() {
        CreateWorkspaceRequest request = new CreateWorkspaceRequest();
        request.setName("Ekip");
        request.setOwnerId(4L);

        Workspace savedWorkspace = new Workspace();
        savedWorkspace.setId(1L);
        when(workspaceRepository.save(any(Workspace.class))).thenReturn(savedWorkspace);

        Workspace result = workspaceService.create(request);

        ArgumentCaptor<WorkspaceMember> memberCaptor = ArgumentCaptor.forClass(WorkspaceMember.class);
        verify(memberRepository).save(memberCaptor.capture());
        WorkspaceMember owner = memberCaptor.getValue();

        assertEquals(1L, result.getId());
        assertEquals(1L, owner.getWorkspaceId());
        assertEquals(4L, owner.getUserId());
        assertEquals(WorkspaceRole.SAHIP, owner.getRole());
    }

    @Test
    void mevcutUyeTekrarEklenemez() {
        Workspace workspace = new Workspace();
        workspace.setId(1L);
        when(workspaceRepository.findById(1L)).thenReturn(Optional.of(workspace));
        when(memberRepository.existsByWorkspaceIdAndUserId(1L, 2L)).thenReturn(true);

        AddMemberRequest request = new AddMemberRequest();
        request.setUserId(2L);

        assertThrows(BusinessException.class, () -> workspaceService.addMember(1L, request));
        verify(memberRepository, never()).save(any(WorkspaceMember.class));
    }

    @Test
    void yeniUyeyeSahipRoluVerilemez() {
        Workspace workspace = new Workspace();
        workspace.setId(1L);
        when(workspaceRepository.findById(1L)).thenReturn(Optional.of(workspace));
        when(memberRepository.existsByWorkspaceIdAndUserId(1L, 2L)).thenReturn(false);

        AddMemberRequest request = new AddMemberRequest();
        request.setUserId(2L);
        request.setRole(WorkspaceRole.SAHIP);

        assertThrows(BusinessException.class, () -> workspaceService.addMember(1L, request));
        verify(memberRepository, never()).save(any(WorkspaceMember.class));
    }

    @Test
    void workspaceSahibiCikarilamaz() {
        Workspace workspace = new Workspace();
        workspace.setId(1L);
        workspace.setOwnerId(4L);
        when(workspaceRepository.findById(1L)).thenReturn(Optional.of(workspace));

        assertThrows(BusinessException.class, () -> workspaceService.removeMember(1L, 4L));
        verify(memberRepository, never()).delete(any(WorkspaceMember.class));
    }

    @Test
    void bulunmayanWorkspaceHataVerir() {
        when(workspaceRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> workspaceService.getById(1L));
    }
}
