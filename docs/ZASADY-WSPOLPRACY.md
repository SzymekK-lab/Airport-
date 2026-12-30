# Zasady współpracy

Jedna aplikacja, jeden `main`, osobna gałąź dla każdej osoby. Moduły można łączyć w dowolnej kolejności, jeśli każdy zmienia tylko swoje katalogi.

## Kto za co odpowiada

| Moduł | Osoba | Gałąź | Katalog `<moduł>` | Nr migracji |
|---|---|---|---|---|
| M1 Loty i ATC | Radosław Podgórski | `modul/m1-loty` | `flights` | 1 |
| M2 Portal i sprzedaż | Kacper Putyra | `modul/m2-rezerwacje` | `reservations` | 2 |
| M3 Odprawa i terminal | Paweł Śmietana | `modul/m3-odprawa` | `checkin` | 3 |
| M4 Bagaż i obsługa naziemna | Kacper Madziar | `modul/m4-bagaz` | `baggage` | 4 |
| M5 Personel i infrastruktura | Daniel Ziobroń | `modul/m5-personel` | `staff` | 5 |
| M6 Bezpieczeństwo i usługi | Karol Wójcik | `modul/m6-bezpieczenstwo` | `security` | 6 |
| CORE | Karol Wójcik | `modul/core` | `core` | 7 |
| Panel dyrektora | Szymon Kaletka | `modul/panel-dyrektora` | `dashboard` | 8 |

Na gałęzi modułu zmieniasz wyłącznie:

- `backend/src/main/java/pl/zsol/<moduł>/` i `backend/src/test/java/pl/zsol/<moduł>/`
- `backend/src/main/resources/db/migration/<moduł>/`
- `frontend/src/modules/<moduł>/`
- `docs/moduly/`: plik lub katalog o nazwie swojej gałęzi, np. `m1-loty.md`

Wszystko inne jest wspólne: `pom.xml`, `package.json`, `application.yaml`, `shared`, `app`, `db/migration/base`, testy w `architecture` i `support`. Zmianę wspólną zgłoś kierownikowi. Trafia do `main` osobnym pull requestem, a potem każdy pobiera ją do siebie.

## Praca z gałęzią

Pierwszy raz:

```bash
git clone https://github.com/SzymekK-lab/Airport-.git
cd Airport-
git config user.name "Imię Nazwisko"
git config user.email "adres przypisany do Twojego konta GitHub"
git switch -c modul/m1-loty origin/main --no-track   # nazwa swojej gałęzi
git push -u origin modul/m1-loty
```

Codziennie, zanim zaczniesz:

```bash
git fetch origin
git merge origin/main
```

Przed pull requestem uruchom z katalogu głównego:

```bash
scripts/sprawdz-zakres.sh
(cd backend && ./mvnw verify)
(cd frontend && npm run build && npm test)
```

Na Windows używaj Git Bash. Testy backendu wymagają włączonego Dockera.

1. Otwieraj pull request po każdym pakiecie WBS, a nie jeden na koniec.
2. Kierownik scala go przez **Create a merge commit**. Zachowuje to commity autora i pozwala dalej pracować na tej samej gałęzi. „Squash and merge” na gałęzi, która żyje dalej, prowadzi do konfliktów.
3. Nie używaj `push --force` i nie wypychaj bezpośrednio do `main`.
4. Każdy commituje własną pracę ze swojego konta. Opis zmiany po polsku, w trybie rozkazującym, np. „Dodaj historię zmian lotu”.
5. Konflikt w pliku spoza Twojego modułu oznacza, że zmieniono coś wspólnego. Nie rozwiązuj go samodzielnie, zapytaj kierownika.

## Zaślepki

Każdy moduł ma w pakiecie `stub` tymczasową implementację swojego kontraktu na danych demonstracyjnych. Dzięki niej pozostałe moduły działają, zanim Twój będzie gotowy.

Gdy piszesz prawdziwą usługę, w tym samym commicie usuń zaślepkę. Dwie implementacje jednego interfejsu zatrzymają start aplikacji. Możesz przechodzić stopniowo: przepisuj w zaślepce metodę po metodzie na odczyt z bazy, a na końcu przenieś klasę i zmień jej nazwę.

Zaślepki innych modułów zostaw ich właścicielom.

## Baza danych

- Schemat i tabele z Laboratorium 3 już istnieją. Nazwy tłumaczy [słownik danych](SLOWNIK-DANYCH.md).
- Zmianę swojej tabeli dopisz nową migracją: `V<RRRRMMDDGGMM>_<nr migracji>__opis.sql`, np. `V202701201430_1__blokada_przydzialow.sql`.
- Nie edytuj migracji, która jest już w `main`. Flyway odmówi wtedy startu u innych osób.
- Nie zapisuj do cudzych tabel ani nie czytaj ich zapytaniem. Użyj kontraktu. Klucz obcy do cudzej tabeli jest dozwolony.
- W encji trzymaj samo `UUID` obiektu z innego modułu, bez relacji JPA.
- Klasy `@Entity` w całym systemie muszą mieć różne nazwy.
- Nowa kolumna w istniejącej tabeli ma być opcjonalna albo mieć wartość domyślną. Inaczej przestaną działać dane demonstracyjne.

## Co pilnuje zasad

Te kontrole działają lokalnie i przy każdym pull requeście:

| Kontrola | Co wykrywa |
|---|---|
| `scripts/sprawdz-zakres.sh` | pliki spoza modułu |
| `ModuleBoundariesTest` | użycie wewnętrznych klas innego modułu i pętle zależności |
| `EndpointConventionsTest` | cudze adresy REST i brak `@PreAuthorize` |
| `MigrationConventionsTest` | złe nazwy migracji |
| `conventions.test.ts` | cudze adresy ekranów i importy między modułami |
