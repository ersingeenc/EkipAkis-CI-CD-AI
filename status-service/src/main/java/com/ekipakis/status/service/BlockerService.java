package com.ekipakis.status.service;

import com.ekipakis.status.client.WorkspaceClient;
import com.ekipakis.status.dto.CreateBlockerRequest;
import com.ekipakis.status.entity.Blocker;
import com.ekipakis.status.enums.BlockerPriority;
import com.ekipakis.status.enums.BlockerStatus;
import com.ekipakis.status.exception.AuthorizationException;
import com.ekipakis.status.exception.ResourceNotFoundException;
import com.ekipakis.status.repository.BlockerRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BlockerService {

    private final BlockerRepository blockerRepository;
    private final WorkspaceClient workspaceClient;

    public BlockerService(
            BlockerRepository blockerRepository,
            WorkspaceClient workspaceClient) {

        this.blockerRepository =
                blockerRepository;

        this.workspaceClient =
                workspaceClient;
    }

    public Blocker create(
            CreateBlockerRequest request,
            Long userId,
            String role) {

        validateWorkspaceAccess(
                request.getWorkspaceId(),
                userId,
                role
        );

        BlockerPriority priority =
                request.getPriority();

        if (priority == null) {
            priority = BlockerPriority.ORTA;
        }

        Blocker blocker =
                Blocker.builder()
                        .workspaceId(
                                request.getWorkspaceId()
                        )
                        .userId(userId)
                        .taskId(
                                request.getTaskId()
                        )
                        .title(
                                request.getTitle()
                        )
                        .description(
                                request.getDescription()
                        )
                        .priority(priority)
                        .status(
                                BlockerStatus.ACIK
                        )
                        .build();

        return blockerRepository.save(
                blocker
        );
    }

    public Blocker getById(Long id) {

        return blockerRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Blocker bulunamadı."
                        )
                );
    }

    public List<Blocker> getByWorkspace(
            Long workspaceId,
            Long requesterId,
            String role) {

        validateWorkspaceAccess(
                workspaceId,
                requesterId,
                role
        );

        return blockerRepository
                .findByWorkspaceIdOrderByCreatedAtDesc(
                        workspaceId
                );
    }

    public List<Blocker> getByUser(
            Long targetUserId,
            Long requesterId,
            String role) {

        if (!"YONETICI".equals(role)
                && !targetUserId
                .equals(requesterId)) {

            throw new AuthorizationException(
                    "Başka bir kullanıcının blocker kayıtlarını görüntüleyemezsiniz."
            );
        }

        return blockerRepository
                .findByUserIdOrderByCreatedAtDesc(
                        targetUserId
                );
    }

    public List<Blocker> getByWorkspaceAndStatus(
            Long workspaceId,
            BlockerStatus status,
            Long requesterId,
            String role) {

        validateWorkspaceAccess(
                workspaceId,
                requesterId,
                role
        );

        return blockerRepository
                .findByWorkspaceIdAndStatusOrderByCreatedAtDesc(
                        workspaceId,
                        status
                );
    }

    public Blocker updateStatus(
            Long id,
            BlockerStatus newStatus,
            Long requesterId,
            String role) {

        Blocker blocker =
                getById(id);

        validateWorkspaceAccess(
                blocker.getWorkspaceId(),
                requesterId,
                role
        );

        if ("UYE".equals(role)
                && !blocker
                .getUserId()
                .equals(requesterId)) {

            throw new AuthorizationException(
                    "Sadece kendi blocker kaydınızı güncelleyebilirsiniz."
            );
        }

        blocker.setStatus(
                newStatus
        );

        if (newStatus
                == BlockerStatus.COZULDU) {

            blocker.setResolvedAt(
                    LocalDateTime.now()
            );

        } else {

            blocker.setResolvedAt(null);
        }

        return blockerRepository.save(
                blocker
        );
    }

    public void delete(
            Long id,
            Long requesterId,
            String role) {

        Blocker blocker =
                getById(id);

        boolean owner =
                blocker.getUserId()
                        .equals(requesterId);

        boolean privileged =
                "YONETICI".equals(role)
                        || "TAKIM_LIDERI".equals(role);

        if (!owner && !privileged) {

            throw new AuthorizationException(
                    "Bu blocker kaydını silme yetkiniz yok."
            );
        }

        blockerRepository.delete(
                blocker
        );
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