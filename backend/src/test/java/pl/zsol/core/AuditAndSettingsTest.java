package pl.zsol.core;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.context.transaction.TestTransaction;
import pl.zsol.core.api.AuditApi;
import pl.zsol.core.api.Role;
import pl.zsol.shared.demo.DemoIds;
import pl.zsol.support.IntegrationTest;

class AuditAndSettingsTest extends IntegrationTest {

    @org.springframework.beans.factory.annotation.Autowired
    private AuditApi audit;

    @Test
    void administratorUpdatesSettingAndFindsItsAuditDetails() throws Exception {
        UUID administratorId = DemoIds.ACCOUNT_ADMIN;
        var settingResult = mvc.perform(put("/api/v1/settings/core.demo.flag")
                        .with(as(Role.SYSTEM_ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"value":"enabled"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authorId").value(administratorId.toString()))
                .andExpect(jsonPath("$.changedAt").isNotEmpty())
                .andReturn();

        String settingId = JsonPath.read(settingResult.getResponse().getContentAsString(), "$.id");
        String correlationId = settingResult.getResponse().getHeader("X-Correlation-Id");
        Instant changedAt = Instant.parse(JsonPath.read(
                settingResult.getResponse().getContentAsString(), "$.changedAt"));
        String from = changedAt.minusSeconds(5).toString();
        String to = changedAt.plusSeconds(5).toString();

        var eventsResult = mvc.perform(get("/api/v1/audit-events")
                        .with(as(Role.SYSTEM_ADMIN))
                        .param("from", from)
                        .param("to", to)
                        .param("kind", "SETTING_CHANGED")
                        .param("accountId", administratorId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[?(@.objectId == '%s')].accountId".formatted(settingId))
                        .value(hasItem(administratorId.toString())))
                .andExpect(jsonPath("$.items[?(@.objectId == '%s')].correlationId".formatted(settingId))
                        .value(hasItem(correlationId)))
                .andReturn();

        List<String> auditEventIds = JsonPath.read(eventsResult.getResponse().getContentAsString(),
                "$.items[?(@.objectId == '%s')].id".formatted(settingId));
        String auditEventId = auditEventIds.getFirst();
        mvc.perform(get("/api/v1/audit-events/{id}", auditEventId).with(as(Role.SYSTEM_ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kind").value("SETTING_CHANGED"))
                .andExpect(jsonPath("$.description").value("Zmieniono parametr core.demo.flag."));
    }

    @Test
    void auditEntryIsCommittedWhenCallingTransactionWillRollBack() throws Exception {
        TestTransaction.flagForRollback();
        String kind = "ROLLBACK_TEST_" + UUID.randomUUID();
        audit.log(AuditApi.Level.ERROR, DemoIds.ACCOUNT_ADMIN, "core", kind, null, "Test dziennika.");

        mvc.perform(get("/api/v1/audit-events")
                        .with(as(Role.SYSTEM_ADMIN))
                        .param("kind", kind)
                        .param("accountId", DemoIds.ACCOUNT_ADMIN.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].kind").value(kind))
                .andExpect(jsonPath("$.items[0].level").value("ERROR"));
    }

    @Test
    void onlySystemAdministratorCanReadOrChangeCoreSettingsAndAudit() throws Exception {
        mvc.perform(get("/api/v1/settings").with(as(Role.PASSENGER)))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/audit-events").with(as(Role.PASSENGER)))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/v1/settings/core.demo.flag")
                        .with(as(Role.PASSENGER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"value":"enabled"}"""))
                .andExpect(status().isForbidden());
    }

    @Test
    void invalidSettingKeysAreRejectedWithBadRequest() throws Exception {
        mvc.perform(put("/api/v1/settings/   ")
                        .with(as(Role.SYSTEM_ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"value":"enabled"}"""))
                .andExpect(status().isBadRequest());

        String tooLongKey = "core." + "a".repeat(96);
        mvc.perform(put("/api/v1/settings/{key}", tooLongKey)
                        .with(as(Role.SYSTEM_ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"value":"enabled"}"""))
                .andExpect(status().isBadRequest());

        mvc.perform(put("/api/v1/settings/core.Demo.Flag")
                        .with(as(Role.SYSTEM_ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"value":"enabled"}"""))
                .andExpect(status().isBadRequest());
    }
}
