package com.worksphere.service;

import com.worksphere.dto.response.AuditLogResponse;
import com.worksphere.dto.response.PagedResponse;
import com.worksphere.entity.User;
import org.springframework.data.domain.Pageable;

/**
 * Service for recording and querying immutable system audit logs.
 */
public interface AuditLogService {

    void log(User actor, String action, String entityType, Long entityId, String details);

    PagedResponse<AuditLogResponse> getAuditLogs(Pageable pageable);
}
