package pl.zsol.core.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.zsol.core.api.CurrentUser;
import pl.zsol.core.api.Role;
import pl.zsol.shared.error.UnauthorizedException;

/** Sesje w bazie. Przeglądarka dostaje losowy token, a baza przechowuje tylko jego skrót. */
@Service
class SessionService {

    private final AccountRepository accounts;
    private final SessionRepository sessions;
    private final PasswordEncoder passwords;
    private final Clock clock;
    private final Duration ttl;
    private final SecureRandom random = new SecureRandom();
    private final String unknownAccountHash;

    SessionService(AccountRepository accounts, SessionRepository sessions, PasswordEncoder passwords, Clock clock,
            @Value("${zsol.session.ttl}") Duration ttl) {
        this.accounts = accounts;
        this.sessions = sessions;
        this.passwords = passwords;
        this.clock = clock;
        this.ttl = ttl;
        this.unknownAccountHash = passwords.encode("nieistniejące-konto");
    }

    record Login(String token, CurrentUser user) {
    }

    @Transactional
    Login login(String email, String password) {
        Optional<AccountEntity> account = accounts.findByEmail(email.strip().toLowerCase(Locale.ROOT));
        // Skrót liczymy także dla nieznanego adresu, żeby czas odpowiedzi nie zdradzał istnienia konta
        String hash = account.map(AccountEntity::getPasswordHash).orElse(unknownAccountHash);
        boolean matches = passwords.matches(password, hash);
        if (account.isEmpty() || !matches || !account.get().isActive()) {
            throw new UnauthorizedException("Nieprawidłowy e-mail lub hasło.");
        }
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sessions.save(new SessionEntity(account.get().getId(), hash(token), clock.instant().plus(ttl)));
        return new Login(token, toUser(account.get()));
    }

    @Transactional(readOnly = true)
    Optional<CurrentUser> authenticate(String token) {
        return sessions.findByTokenHash(hash(token))
                .filter(session -> session.isValidAt(clock.instant()))
                .flatMap(session -> accounts.findById(session.getAccountId()))
                .filter(AccountEntity::isActive)
                .map(this::toUser);
    }

    @Transactional
    void logout(String token) {
        sessions.findByTokenHash(hash(token)).ifPresent(SessionEntity::revoke);
    }

    private CurrentUser toUser(AccountEntity account) {
        return new CurrentUser(account.getId(), account.getEmail(), account.getFirstName(), account.getLastName(),
                accounts.findRoleNames(account.getId()).stream().map(Role::valueOf)
                        .collect(Collectors.toUnmodifiableSet()));
    }

    private static String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
