package com.ekipakis.status.service;

import com.ekipakis.status.client.WorkspaceClient;
import com.ekipakis.status.dto.CreateStatusRequest;
import com.ekipakis.status.entity.WorkStatus;
import com.ekipakis.status.exception.AuthorizationException;
import com.ekipakis.status.exception.ResourceNotFoundException;
import com.ekipakis.status.repository.WorkStatusRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class StatusService {

    private final WorkStatusRepository repository;
    private final WorkspaceClient workspaceClient;

    public StatusService(
            WorkStatusRepository repository,
            WorkspaceClient workspaceClient) {

        this.repository = repository;
        this.workspaceClient = workspaceClient;
    }

    @Transactional
    public WorkStatus create(
            CreateStatusRequest request,
            Long userId,
            String role) {

        validateWorkspaceAccess(
                request.getWorkspaceId(),
                userId,
                role
        );

        LocalDate today =
                LocalDate.now();

        Optional<WorkStatus> existing =
                repository
                        .findByWorkspaceIdAndUserIdAndStatusDate(
                                request.getWorkspaceId(),
                                userId,
                                today
                        );

        /*
         * Kullanıcı bugün zaten status
         * girdiyse yeni kayıt yerine güncelliyoruz.
         */
        if (existing.isPresent()) {

            WorkStatus status =
                    existing.get();

            status.setYesterday(
                    request.getYesterday()
            );

            status.setToday(
                    request.getToday()
            );

            return repository.save(status);
        }

        WorkStatus status =
                WorkStatus.builder()
                        .userId(userId)
                        .workspaceId(
                                request.getWorkspaceId()
                        )
                        .yesterday(
                                request.getYesterday()
                        )
                        .today(
                                request.getToday()
                        )
                        .statusDate(today)
                        .build();

        return repository.save(status);
    }

    public List<WorkStatus> getAll(
            String role) {

        if (!"YONETICI".equals(role)) {

            throw new AuthorizationException(
                    "Tüm çalışma durumlarını görüntüleme yetkiniz yok."
            );
        }

        return repository.findAll();
    }

    public WorkStatus getById(
            Long id,
            Long requesterId,
            String role) {

        WorkStatus status =
                repository
                        .findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Çalışma durumu bulunamadı."
                                )
                        );

        validateWorkspaceAccess(
                status.getWorkspaceId(),
                requesterId,
                role
        );

        return status;
    }

    public List<WorkStatus> getByUser(
            Long targetUserId,
            Long requesterId,
            String role) {

        if (!"YONETICI".equals(role)
                && !requesterId.equals(targetUserId)) {

            throw new AuthorizationException(
                    "Başka bir kullanıcının tüm çalışma geçmişini görüntüleyemezsiniz."
            );
        }

        return repository
                .findByUserIdOrderByStatusDateDesc(
                        targetUserId
                );
    }

    public List<WorkStatus> getByWorkspace(
            Long workspaceId,
            Long requesterId,
            String role) {

        validateWorkspaceAccess(
                workspaceId,
                requesterId,
                role
        );

        return repository
                .findByWorkspaceIdOrderByStatusDateDesc(
                        workspaceId
                );
    }

    public List<WorkStatus> getUserStatusesInWorkspace(
            Long workspaceId,
            Long targetUserId,
            Long requesterId,
            String role) {

        validateWorkspaceAccess(
                workspaceId,
                requesterId,
                role
        );

        return repository
                .findByWorkspaceIdAndUserIdOrderByStatusDateDesc(
                        workspaceId,
                        targetUserId
                );
    }

    public WorkStatus getLatestStatus(
            Long workspaceId,
            Long userId) {

        return repository
                .findFirstByWorkspaceIdAndUserIdOrderByStatusDateDesc(
                        workspaceId,
                        userId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Kullanıcının çalışma durumu bulunamadı."
                        )
                );
    }

    public void delete(
            Long id,
            Long requesterId,
            String role) {

        WorkStatus status =
                repository
                        .findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Çalışma durumu bulunamadı."
                                )
                        );

        boolean owner =
                status.getUserId()
                        .equals(requesterId);

        boolean privileged =
                "YONETICI".equals(role)
                        || "TAKIM_LIDERI".equals(role);

        if (!owner && !privileged) {

            throw new AuthorizationException(
                    "Bu çalışma durumunu silme yetkiniz yok."
            );
        }

        repository.delete(status);
    }

    private void validateWorkspaceAccess(
            Long workspaceId,
            Long userId,
            String role) {

        if ("YONETICI".equals(role)) {
            return;
        }

        boolean member =
                workspaceClient.isMember(
                        workspaceId,
                        userId
                );

        if (!member) {

            throw new AuthorizationException(
                    "Bu workspace'e erişim yetkiniz yok."
            );
        }
    }
}