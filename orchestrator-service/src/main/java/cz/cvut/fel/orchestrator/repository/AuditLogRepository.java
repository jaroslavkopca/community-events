package cz.cvut.fel.orchestrator.repository;

import cz.cvut.fel.orchestrator.audit.AuditLog;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface AuditLogRepository extends ElasticsearchRepository<AuditLog, String> {}
