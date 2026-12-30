# Kontrakty między modułami

Źródłem prawdy jest kod w pakietach `pl.zsol.<moduł>.api`. Ten dokument pokazuje całość na jednej stronie. Podstawą są SRS 1.4 z Laboratorium 2 i specyfikacja integracji zespołu.

## Kto kogo wywołuje

Interfejs `*Api` wolno wstrzyknąć tylko w kierunku z tabeli. Kierunki nie tworzą pętli.

| Moduł | Może używać |
|---|---|
| `staff` (M5) | `core` |
| `flights` (M1) | `core`, `staff` |
| `reservations` (M2) | `core`, `flights` |
| `checkin` (M3) | `core`, `flights`, `reservations`, `staff` |
| `baggage` (M4) | `core`, `flights`, `reservations`, `checkin`, `staff` |
| `security` (M6) | wszystkie powyższe |
| `dashboard` | wszystkie moduły |

W drugą stronę moduły informują się zdarzeniami. Zdarzenie, typ `View` i enum z pakietu `api` może zaimportować każdy.

## Zdarzenia

| Zdarzenie | Publikuje | Kto reaguje |
|---|---|---|
| `FlightChangedEvent` | M1 | M2 obsługuje rezerwacje i powiadomienia, M3 blokuje odprawę, M4 zmienia plan obsługi |
| `ReservationConfirmedEvent` | M2 | opcjonalnie M3 |
| `ReservationClosedEvent` | M2 | M3 zwalnia fotele i karty, M6 anuluje zamówienia |
| `CheckInCompletedEvent` | M3 | M4 |
| `TaskStatusChangedEvent` | M5 | M4 aktualizuje operację naziemną |
| `ResourceAvailabilityChangedEvent` | M5 | M1 weryfikuje przydziały |
| `IncidentReportedEvent` | M1, M3, M4, M5 | M6 tworzy incydent |

Publikacja: `ApplicationEventPublisher.publishEvent(...)` wewnątrz transakcji. Odbiór w innym module:

```java
@TransactionalEventListener
@Transactional(propagation = Propagation.REQUIRES_NEW)
public void on(FlightChangedEvent event) { ... }
```

Odbiorca działa po zatwierdzeniu zmiany nadawcy, więc jego błąd jej nie cofa. Zdarzenie może przyjść dla obiektu, którego moduł nie zna. Wtedy je pomiń. Testy modułu działają w transakcji, która jest wycofywana, dlatego metodę odbiorcy wywołuj w nich bezpośrednio.

## Adresy

Wszystkie zaczynają się od `/api/v1/`. Adresy pod `/api/v1/public/` działają bez logowania, pozostałe muszą mieć `@PreAuthorize`. Pierwszy człon należy do jednego modułu:

| Moduł | REST | Ekrany |
|---|---|---|
| CORE | `auth`, `accounts`, `roles`, `settings`, `audit-events`, `notifications` | `/logowanie`, `/rejestracja`, `/odzyskiwanie-hasla`, `/administracja`, `/powiadomienia` |
| M1 | `flights`, `airlines`, `aircraft`, `airports`, `resources`, `resource-allocations`, `atc-clearances` | `/loty` |
| M2 | `reservations`, `passengers`, `payments`, `tickets`, `offers` | `/`, `/rezerwacje`, `/profil` |
| M3 | `check-ins`, `boarding-passes`, `boardings`, `seats`, `gates`, `checkin-desks`, `terminals`, `passenger-flows`, `fids` | `/odprawa`, `/terminal` |
| M4 | `baggage`, `baggage-cases`, `ground-operations` | `/bagaz`, `/obsluga-naziemna` |
| M5 | `employees`, `departments`, `work-schedules`, `assignments`, `tasks`, `equipment`, `faults`, `inspections`, `cleaning` | `/personel`, `/utrzymanie` |
| M6 | `incidents`, `access-permissions`, `airport-services`, `service-orders`, `parking`, `complaints`, `lost-items` | `/bezpieczenstwo`, `/uslugi`, `/reklamacje` |
| Panel | `dashboard`, `reports` | `/panel` |

## Role i konta demonstracyjne

Hasło wszystkich kont: `Demo1234!`

| Rola | Aktor z SRS | Konto |
|---|---|---|
| `PASSENGER` | pasażer | `pasazer@zsol.test`, `pasazer2@zsol.test` |
| `CHECKIN_AGENT` | pracownik odprawy | `odprawa@zsol.test` |
| `GROUND_HANDLER` | pracownik obsługi naziemnej | `naziemna@zsol.test` |
| `ATC_CONTROLLER` | kontroler ruchu lotniczego | `atc@zsol.test` |
| `TERMINAL_AGENT` | pracownik terminala | `terminal@zsol.test` |
| `TECHNICIAN` | pracownik techniczny | `technik@zsol.test` |
| `SECURITY_OFFICER` | pracownik bezpieczeństwa | `ochrona@zsol.test` |
| `ADMINISTRATION` | pracownik administracji | `administracja@zsol.test` |
| `DIRECTOR` | dyrektor lotniska | `dyrektor@zsol.test` |
| `SYSTEM_ADMIN` | administrator systemu | `admin@zsol.test` |

Zalogowaną osobę daje `@AuthenticationPrincipal CurrentUser user`. Rola nie wystarcza do danych pasażera: sprawdź też, czy obiekt należy do niego (`ReservationsApi.isBuyer`).

Kwalifikacje pracowników w `StaffApi.availableEmployees`: `CHECKIN`, `GROUND`, `ATC`, `TERMINAL`, `TECHNICAL`, `SECURITY`.

## Błędy

Moduł rzuca wyjątek z `pl.zsol.shared.error`, a odpowiedź JSON buduje się sama.

| Wyjątek | Kod | Kiedy |
|---|---|---|
| walidacja `@Valid` | 400 | złe pole, komunikat trafia do `fields` |
| `UnauthorizedException` | 401 | brak ważnej sesji |
| `ForbiddenException` | 403 | cudzy obiekt |
| `NotFoundException` | 404 | obiekt nie istnieje |
| `ConflictException` | 409 | zajęte miejsce, kolizja czasu, duplikat |
| `BusinessRuleException` | 422 | niedozwolony stan lub przejście statusu |

## Wspólne standardy

- Kod, tabele i JSON po angielsku. Teksty dla użytkownika po polsku.
- Identyfikatory `UUID`. Czas jako `Instant` w UTC, aktualny czas z beana `Clock`. Kwoty jako `BigDecimal` w PLN.
- Listy, które mogą urosnąć, zwracają `PageResponse` (parametry `page` i `size`).
- Encja nie wychodzi z modułu. Kontroler zwraca rekord DTO, a inne moduły dostają typ `View`.
- Dokumentacja wszystkich adresów: <http://localhost:8080/swagger-ui.html>.

## Zmiana kontraktu

1. Opisz, czego brakuje i kto z tego korzysta.
2. Uzgodnij to z właścicielem kontraktu i użytkownikami.
3. Kierownik zatwierdza zmianę.
4. Zmiana trafia do `main` małym, osobnym pull requestem.

Dodawaj nowe metody i pola. Nie zmieniaj znaczenia ani nazw istniejących.
