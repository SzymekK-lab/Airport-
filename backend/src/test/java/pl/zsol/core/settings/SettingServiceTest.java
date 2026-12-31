package pl.zsol.core.settings;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.dao.DataIntegrityViolationException;
import pl.zsol.core.api.AuditApi;
import pl.zsol.core.api.CurrentUser;
import pl.zsol.core.api.Role;

class SettingServiceTest {

    @Test
    void rejectedSaveDoesNotCreateAuditEntry() {
        var settings = Mockito.mock(CoreSettingRepository.class);
        var audit = Mockito.mock(AuditApi.class);
        var clock = Clock.fixed(Instant.parse("2026-12-31T12:00:00Z"), ZoneOffset.UTC);
        var service = new SettingService(settings, audit, clock);
        var author = new CurrentUser(java.util.UUID.randomUUID(), "admin@zsol.test",
                "Test", "Admin", java.util.Set.of(Role.SYSTEM_ADMIN));

        when(settings.findByKey("core.demo.flag")).thenReturn(java.util.Optional.empty());
        when(settings.saveAndFlush(any(CoreSettingEntity.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate key"));

        assertThrows(DataIntegrityViolationException.class,
                () -> service.update("core.demo.flag", "enabled", author));
        verify(audit, never()).log(any(), any(), any(), any(), any(), any());
    }
}
