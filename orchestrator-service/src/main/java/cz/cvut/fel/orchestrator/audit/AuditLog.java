package cz.cvut.fel.orchestrator.audit;

import java.time.Instant;
import java.util.UUID;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

@Document(indexName = "audit-log")
@Data
public class AuditLog {

    @Id
    private String id = UUID.randomUUID().toString();
    private String userId;
    private String action;
    private String description;
    private Instant timestamp;

}
