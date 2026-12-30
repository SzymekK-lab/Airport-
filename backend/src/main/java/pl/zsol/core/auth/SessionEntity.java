package pl.zsol.core.auth;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(schema = "core", name = "session")
class SessionEntity {

    @Id
    private UUID id;
    private UUID accountId;
    private String tokenHash;
    private Instant expiresAt;
    private boolean revoked;

    protected SessionEntity() {
    }

    SessionEntity(UUID accountId, String tokenHash, Instant expiresAt) {
        this.id = UUID.randomUUID();
        this.accountId = accountId;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
    }

    UUID getAccountId() {
        return accountId;
    }

    boolean isValidAt(Instant now) {
        return !revoked && expiresAt.isAfter(now);
    }

    void revoke() {
        revoked = true;
    }
}
