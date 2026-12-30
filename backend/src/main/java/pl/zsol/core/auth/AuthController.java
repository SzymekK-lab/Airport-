package pl.zsol.core.auth;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pl.zsol.core.api.CurrentUser;

@RestController
@RequestMapping("/api/v1/public/auth")
class AuthController {

    private final SessionService sessions;
    private final Duration ttl;
    private final boolean secureCookie;

    AuthController(SessionService sessions, @Value("${zsol.session.ttl}") Duration ttl,
            @Value("${zsol.session.secure-cookie}") boolean secureCookie) {
        this.sessions = sessions;
        this.ttl = ttl;
        this.secureCookie = secureCookie;
    }

    record LoginRequest(@NotBlank(message = "Podaj e-mail.") String email,
            @NotBlank(message = "Podaj hasło.") String password) {
    }

    @PostMapping("/login")
    CurrentUser login(@Valid @RequestBody LoginRequest body, HttpServletResponse response) {
        var login = sessions.login(body.email(), body.password());
        response.addHeader(HttpHeaders.SET_COOKIE, cookie(login.token(), ttl).toString());
        return login.user();
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void logout(@CookieValue(name = SessionFilter.COOKIE, required = false) String token,
            HttpServletResponse response) {
        if (token != null) {
            sessions.logout(token);
        }
        response.addHeader(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO).toString());
    }

    /** 200 z użytkownikiem albo 204, gdy nikt nie jest zalogowany. */
    @GetMapping("/me")
    ResponseEntity<CurrentUser> me(@AuthenticationPrincipal CurrentUser user) {
        return user == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(user);
    }

    private ResponseCookie cookie(String value, Duration maxAge) {
        return ResponseCookie.from(SessionFilter.COOKIE, value)
                .httpOnly(true).secure(secureCookie).sameSite("Strict").path("/").maxAge(maxAge).build();
    }
}
