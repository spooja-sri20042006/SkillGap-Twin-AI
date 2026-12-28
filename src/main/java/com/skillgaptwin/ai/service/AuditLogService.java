package com.skillgaptwin.ai.service;

import com.skillgaptwin.ai.entity.AuditLog;
import com.skillgaptwin.ai.entity.User;
import com.skillgaptwin.ai.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Records non-sensitive security and profile audit events.
 * Never logs passwords, password hashes, tokens, or secrets.
 */
@Service
public class AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogService.class);

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void record(User user, String action, String entityType, Long entityId, String description) {
        try {
            AuditLog entry = new AuditLog();
            entry.setUser(user);
            entry.setAction(action);
            entry.setEntityType(entityType);
            entry.setEntityId(entityId);
            entry.setDescription(description);
            auditLogRepository.save(entry);
        } catch (Exception ex) {
            log.warn("Failed to persist audit event {}: {}", action, ex.getClass().getSimpleName());
        }
    }
}
