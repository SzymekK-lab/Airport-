package pl.zsol.core.auth;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface AccountRepository extends JpaRepository<AccountEntity, UUID> {

    Optional<AccountEntity> findByEmail(String email);

    @Query(value = """
            SELECT r.name FROM core.role r
            JOIN core.account_role ar ON ar.role_id = r.id
            WHERE ar.account_id = :accountId""", nativeQuery = true)
    List<String> findRoleNames(UUID accountId);
}
