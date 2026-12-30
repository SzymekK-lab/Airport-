package pl.zsol.core.auth;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(schema = "core", name = "account")
class AccountEntity {

    @Id
    private UUID id;
    private String email;
    private String passwordHash;
    private boolean active;
    private String firstName;
    private String lastName;

    protected AccountEntity() {
    }

    UUID getId() {
        return id;
    }

    String getEmail() {
        return email;
    }

    String getPasswordHash() {
        return passwordHash;
    }

    boolean isActive() {
        return active;
    }

    String getFirstName() {
        return firstName;
    }

    String getLastName() {
        return lastName;
    }
}
