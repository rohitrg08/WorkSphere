package com.worksphere.service.impl;

import com.worksphere.dto.response.AuditLogResponse;
import com.worksphere.dto.response.PagedResponse;
import com.worksphere.entity.AuditLog;
import com.worksphere.entity.User;
import com.worksphere.repository.AuditLogRepository;
import com.worksphere.service.AuditLogService;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Default implementation of {@link AuditLogService}.
 */
@Service
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogServiceImpl(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    @Transactional
    public void log(User actor, String action, String entityType, Long entityId, String details) {
        if (actor == null) {
            return;
        }
        AuditLog entry = new AuditLog(actor, action, entityType, entityId, details);
        auditLogRepository.save(entry);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<AuditLogResponse> getAuditLogs(Pageable pageable) {
        Page<AuditLog> page = auditLogRepository.findAllByOrderByCreatedAtDesc(pageable);
        List<AuditLogResponse> items = page.getContent().stream()
                .map(this::toResponse)
                .toList();
        return PagedResponse.fromPage(page, items);
    }

    private AuditLogResponse toResponse(AuditLog log) {
        AuditLogResponse dto = new AuditLogResponse();
        dto.setId(log.getId());
        if (log.getUser() != null) {
            dto.setUserId(log.getUser().getId());
            dto.setUserName(log.getUser().getFullName());
        }
        dto.setAction(log.getAction());
        dto.setEntityType(log.getEntityType());
        dto.setEntityId(log.getEntityId());
        dto.setDetails(log.getDetails());
        dto.setCreatedAt(log.getCreatedAt());
        return dto;
    }
}
