package com.ekipakis.workspace.service;

import com.ekipakis.workspace.dto.AddMemberRequest;
import com.ekipakis.workspace.dto.CreateWorkspaceRequest;
import com.ekipakis.workspace.dto.UpdateMemberRoleRequest;
import com.ekipakis.workspace.entity.Workspace;
import com.ekipakis.workspace.entity.WorkspaceMember;
import com.ekipakis.workspace.entity.WorkspaceRole;
import com.ekipakis.workspace.exception.BusinessException;
import com.ekipakis.workspace.exception.ResourceNotFoundException;
import com.ekipakis.workspace.repository.WorkspaceMemberRepository;
import com.ekipakis.workspace.repository.WorkspaceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WorkspaceService {

    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository memberRepository;

    public WorkspaceService(
            WorkspaceRepository workspaceRepository,
            WorkspaceMemberRepository memberRepository) {

        this.workspaceRepository = workspaceRepository;
        this.memberRepository = memberRepository;
    }

    public Workspace getById(Long id) {

        return workspaceRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Workspace bulunamadı."
                        )
                );
    }

    @Transactional
    public Workspace create(
            CreateWorkspaceRequest request) {

        Workspace workspace =
                Workspace.builder()
                        .name(request.getName())
                        .description(
                                request.getDescription()
                        )
                        .ownerId(
                                request.getOwnerId()
                        )
                        .build();

        Workspace savedWorkspace =
                workspaceRepository.save(
                        workspace
                );

        WorkspaceMember ownerMember =
                WorkspaceMember.builder()
                        .workspaceId(
                                savedWorkspace.getId()
                        )
                        .userId(
                                request.getOwnerId()
                        )
                        .role(
                                WorkspaceRole.SAHIP
                        )
                        .build();

        memberRepository.save(
                ownerMember
        );

        return savedWorkspace;
    }

    public List<Workspace> getAll() {

        return workspaceRepository.findAll();
    }

    public WorkspaceMember addMember(
            Long workspaceId,
            AddMemberRequest request) {

        getById(workspaceId);

        boolean exists =
                memberRepository
                        .existsByWorkspaceIdAndUserId(
                                workspaceId,
                                request.getUserId()
                        );

        if (exists) {

            throw new BusinessException(
                    "Kullanıcı zaten workspace üyesi."
            );
        }

        WorkspaceRole role =
                request.getRole();

        if (role == null) {
            role = WorkspaceRole.UYE;
        }

        if (role == WorkspaceRole.SAHIP) {

            throw new BusinessException(
                    "Yeni üyeye SAHIP rolü verilemez."
            );
        }

        WorkspaceMember member =
                WorkspaceMember.builder()
                        .workspaceId(
                                workspaceId
                        )
                        .userId(
                                request.getUserId()
                        )
                        .role(role)
                        .build();

        return memberRepository.save(
                member
        );
    }

    public List<WorkspaceMember> getMembers(
            Long workspaceId) {

        getById(workspaceId);

        return memberRepository
                .findByWorkspaceId(
                        workspaceId
                );
    }

    public WorkspaceMember getMember(
            Long workspaceId,
            Long userId) {

        getById(workspaceId);

        return memberRepository
                .findByWorkspaceIdAndUserId(
                        workspaceId,
                        userId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Workspace üyesi bulunamadı."
                        )
                );
    }

    public boolean isMember(
            Long workspaceId,
            Long userId) {

        getById(workspaceId);

        return memberRepository
                .existsByWorkspaceIdAndUserId(
                        workspaceId,
                        userId
                );
    }

    public List<Workspace> getUserWorkspaces(
            Long userId) {

        List<Long> workspaceIds =
                memberRepository
                        .findByUserId(userId)
                        .stream()
                        .map(
                                WorkspaceMember
                                        ::getWorkspaceId
                        )
                        .toList();

        return workspaceRepository
                .findAllById(
                        workspaceIds
                );
    }

    public Workspace update(
            Long id,
            Workspace newWorkspace) {

        Workspace workspace =
                getById(id);

        workspace.setName(
                newWorkspace.getName()
        );

        workspace.setDescription(
                newWorkspace.getDescription()
        );

        return workspaceRepository.save(
                workspace
        );
    }

    public WorkspaceMember updateMemberRole(
            Long workspaceId,
            Long userId,
            UpdateMemberRoleRequest request) {

        Workspace workspace =
                getById(workspaceId);

        WorkspaceMember member =
                getMember(
                        workspaceId,
                        userId
                );

        if (workspace
                .getOwnerId()
                .equals(userId)) {

            throw new BusinessException(
                    "Workspace sahibinin rolü değiştirilemez."
            );
        }

        if (request.getRole()
                == WorkspaceRole.SAHIP) {

            throw new BusinessException(
                    "Bir üyeye SAHIP rolü verilemez."
            );
        }

        member.setRole(
                request.getRole()
        );

        return memberRepository.save(
                member
        );
    }

    @Transactional
    public void removeMember(
            Long workspaceId,
            Long userId) {

        Workspace workspace =
                getById(workspaceId);

        if (workspace
                .getOwnerId()
                .equals(userId)) {

            throw new BusinessException(
                    "Workspace sahibi workspace'den çıkarılamaz."
            );
        }

        WorkspaceMember member =
                getMember(
                        workspaceId,
                        userId
                );

        memberRepository.delete(
                member
        );
    }
}