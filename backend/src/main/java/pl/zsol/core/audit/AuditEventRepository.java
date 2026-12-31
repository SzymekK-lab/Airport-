package pl.zsol.core.audit;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.JpaRepository;

interface AuditEventRepository extends JpaRepository<CoreAuditEventEntity, UUID>,
        JpaSpecificationExecutor<CoreAuditEventEntity> {
}
