package pl.zsol.core.settings;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pl.zsol.core.api.CurrentUser;

@RestController
@RequestMapping("/api/v1/settings")
@PreAuthorize("hasRole('SYSTEM_ADMIN')")
@Validated
class SettingController {

    private final SettingService settings;

    SettingController(SettingService settings) {
        this.settings = settings;
    }

    @GetMapping
    List<SettingResponse> list() {
        return settings.list();
    }

    @PutMapping("/{key}")
    @ResponseStatus(HttpStatus.OK)
    SettingResponse update(
            @PathVariable
            @Size(min = 3, max = 100, message = "Klucz parametru może mieć od 3 do 100 znaków.")
            @Pattern(regexp = "[a-z0-9]+(?:-[a-z0-9]+)*(?:\\.[a-z0-9]+(?:-[a-z0-9]+)*)+",
                    message = "Klucz musi mieć format moduł.nazwa i zawierać małe litery, cyfry lub myślniki.")
            String key,
            @Valid @RequestBody UpdateSettingRequest request,
            @AuthenticationPrincipal CurrentUser user) {
        return settings.update(key, request.value(), user);
    }
}
