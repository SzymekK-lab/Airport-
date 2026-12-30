# Panel dyrektora

Właściciel: Szymon Kaletka. Pakiety WBS 1.2.2.1 (pulpit operacyjny) i 1.2.2.2 (raporty i eksport), wymaganie WF-038.

Panel tylko czyta dane przez kontrakty modułów. Dopóki moduły mają zaślepki, pokazuje dane demonstracyjne.

## Ekrany

| Adres | Dla kogo | Co robi |
|---|---|---|
| `/panel` | dyrektor, administracja | wskaźniki za dziś, 7 lub 30 dni oraz trzy najbliższe odloty |
| `/panel/raporty` | dyrektor, administracja, technik, ochrona | tworzenie raportu, podgląd, plik CSV lub PDF, własna historia |

## Adresy REST

| Adres | Działanie |
|---|---|
| `GET /api/v1/dashboard?period=TODAY` | wskaźniki; także `LAST_7_DAYS` i `LAST_30_DAYS` |
| `GET /api/v1/reports/types` | raporty dostępne dla roli |
| `POST /api/v1/reports` | tworzy raport i zapisuje go w historii |
| `GET /api/v1/reports` | własna historia, stronicowana |
| `GET /api/v1/reports/{id}` | zapisany raport |
| `GET /api/v1/reports/{id}/csv`, `/pdf` | plik |

## Raporty

| Raport | Role | Źródło |
|---|---|---|
| Loty | dyrektor, administracja | `FlightsApi.flightsBetween` |
| Rezerwacje dzień po dniu | dyrektor, administracja | `ReservationsApi.stats` dla każdego dnia |
| Zestawienie operacyjne | dyrektor, administracja | `stats` wszystkich modułów |
| Usterki i zadania | technik | `StaffApi.stats` |
| Incydenty dzień po dniu | ochrona | `SecurityApi.stats` dla każdego dnia |

## Decyzje

- **Doba lotniska.** Dni liczymy w strefie `Europe/Warsaw`, a moduły dostają przedział `[początek, koniec)` w UTC. Doba zmiany czasu ma 23 lub 25 godzin.
- **Okres pulpitu** kończy się dzisiaj. Przyszłe odloty są w osobnej części „Najbliższe odloty”.
- **Awaria modułu.** Każdy odczyt wskaźników jest zabezpieczony osobno. Klasa `ModuleStats` celowo nie ma `@Transactional`, bo błąd jednego modułu unieważniłby wspólną transakcję.
- **Treść raportu jest zapisywana** w kolumnie `core.report.content`. Ekran, CSV i PDF powstają z tego samego zapisu, więc zgadzają się także po zmianie danych w module.
- **Raport lotów a pulpit.** Raport obejmuje odloty i przyloty, a pulpit liczy tylko planowane odloty. Tak działają metody kontraktu M1.
- **Historia jest prywatna.** Każdy widzi swoje raporty. Cudzy raport daje błąd 404.
- **Okres raportu** ma najwyżej 92 dni.
- **CSV** ma znacznik UTF-8, średniki i przecinek dziesiętny, więc otwiera się poprawnie w polskim Excelu. Tekst wyglądający jak formuła dostaje na początku apostrof.
- **Zdarzenia.** Panel niczego nie publikuje ani nie odbiera. Utworzenie i pobranie raportu zapisuje w dzienniku przez `AuditApi`.

## Propozycja zmian w kontraktach

Obecne kontrakty podają tylko liczby, dlatego raporty technika i ochrony nie mają listy pozycji. Do uzgodnienia z właścicielami, osobnym pull requestem:

```java
// M5, Daniel Ziobroń: usterki zgłoszone w przedziale [from, to)
List<FaultView> faultsBetween(Instant from, Instant to);
record FaultView(UUID id, String description, String location, Instant reportedAt, String status) {}

// M6, Karol Wójcik: incydenty zgłoszone w przedziale [from, to), bez danych pasażera
List<IncidentView> incidentsBetween(Instant from, Instant to);
record IncidentView(UUID id, String category, String priority, Instant reportedAt, IncidentStatus status) {}
```

Tabela `security.incident` nie ma jeszcze daty zgłoszenia. M6 potrzebuje jej także do obecnej metody `stats`.

## Sprawdzenie

| Wymaganie | Test |
|---|---|
| 1.2.2.1: liczba opóźnionych lotów zgodna z M1 | `DashboardTest.delayedFlightsMatchFlightsModuleForSamePeriod` |
| 1.2.2.1: awaria modułu nie ukrywa reszty | `DashboardTest.failingModuleDoesNotHideOthers` |
| WF-038: rodzaj raportu i okres | `ReportTest.filesHaveSameRowsAndPeriodAsScreen`, `wrongPeriodIsRejected` |
| WF-038: dostęp według roli | `ReportTest.roleDecidesWhichReportsAreAvailable` |
| 1.2.2.2: plik zgodny z filtrami na ekranie | `ReportTest.filesHaveSameRowsAndPeriodAsScreen` |
| Bezpieczny CSV, wielostronicowy PDF | `ReportFilesTest` |

Ręcznie:

1. Zaloguj się jako `dyrektor@zsol.test` i otwórz „Panel dyrektora”. Zmień okres.
2. Otwórz „Raporty”, wybierz „Loty” i ustaw „Do” na dzień za tydzień lub później. Loty demonstracyjne są w przyszłości.
3. Utwórz raport, pobierz CSV i PDF. Porównaj okres i liczbę pozycji.
4. Zaloguj się jako `technik@zsol.test` i `ochrona@zsol.test`. Każde konto widzi tylko swój rodzaj raportu.
