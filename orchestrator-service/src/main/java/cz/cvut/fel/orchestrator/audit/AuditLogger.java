package cz.cvut.fel.orchestrator.audit;

import cz.cvut.fel.orchestrator.repository.AuditLogRepository;
import jakarta.annotation.Resource;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class AuditLogger {

    @Resource
    private AuditLogRepository repository;

    public void log(String action, String userId, String description) {
        AuditLog log = new AuditLog();
        log.setId(UUID.randomUUID().toString());
        log.setUserId(userId);
        log.setAction(action);
        log.setDescription(description);
        repository.save(log);
    }

}

