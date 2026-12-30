package pl.zsol.core.api;

import java.util.Set;
import java.util.UUID;

/** Zalogowany użytkownik. W kontrolerze: {@code @AuthenticationPrincipal CurrentUser user}. */
public record CurrentUser(UUID accountId, String email, String firstName, String lastName, Set<Role> roles) {

    public boolean hasRole(Role role) {
        return roles.contains(role);
    }
}
