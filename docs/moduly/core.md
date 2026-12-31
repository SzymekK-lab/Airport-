# CORE

CORE udostępnia wspólne kontrakty kont, ról, audytu, ustawień i powiadomień. W pierwszej części wdrożono dziennik zdarzeń oraz konfigurację systemu; powiadomienia pozostają obsługiwane przez tymczasową zaślepkę.

## Dziennik zdarzeń

- `GET /api/v1/audit-events` — lista stronicowana z opcjonalnymi filtrami `from`, `to`, `kind` i `accountId`; przedział czasu jest półotwarty `[from, to)`.
- `GET /api/v1/audit-events/{id}` — szczegóły wpisu, w tym autor, komponent, opis i identyfikator korelacji.
- Oba adresy wymagają roli `SYSTEM_ADMIN`.
- `AuditApi.log` zapisuje w osobnej transakcji `REQUIRES_NEW`, aby wpis nie został wycofany razem z operacją nadawcy. Identyfikator korelacji pochodzi z `CorrelationIdFilter`; zapisy systemowe bez aktywnego żądania mogą go nie mieć.

## Ustawienia

- `GET /api/v1/settings` — lista parametrów z wartością, autorem zmiany i czasem.
- `PUT /api/v1/settings/{key}` — utworzenie lub aktualizacja parametru; treść: `{"value":"..."}`.
- Oba adresy wymagają roli `SYSTEM_ADMIN`. Każda zmiana tworzy wpis `SETTING_CHANGED` w dzienniku.

Nie dodano migracji: tabele bazowe `core.audit_event` i `core.setting` zawierają wymagane kolumny, w tym `correlation_id`, `author_id` i `changed_at`. `CoreApiStub` udostępnia już tylko `NotificationApi`.

## Wymagania i testy

| Wymaganie | Weryfikacja |
|---|---|
| WF-036 | `AuditAndSettingsTest.auditEntryIsCommittedWhenCallingTransactionWillRollBack` |
| WF-039 | `AuditAndSettingsTest.administratorUpdatesSettingAndFindsItsAuditDetails` |
| WF-048 | `AuditAndSettingsTest.administratorUpdatesSettingAndFindsItsAuditDetails`; kontrola roli w `AuditAndSettingsTest.onlySystemAdministratorCanReadOrChangeCoreSettingsAndAudit` |
| WNF-021 | `AuditAndSettingsTest.administratorUpdatesSettingAndFindsItsAuditDetails` sprawdza zapis correlation ID |
