package pl.zsol.core.settings;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record UpdateSettingRequest(
        @NotBlank(message = "Podaj wartość parametru.")
        @Size(max = 4000, message = "Wartość parametru może mieć najwyżej 4000 znaków.")
        String value) {
}
