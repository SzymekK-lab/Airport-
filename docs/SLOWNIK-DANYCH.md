# Słownik danych

Model z Laboratorium 3 ma 51 encji. W bazie i kodzie używamy nazw angielskich w `snake_case`, zgodnie ze specyfikacją integracji. Kolumny są w plikach `backend/src/main/resources/db/migration/base`.

| Encja z Laboratorium 3 | Tabela | Właściciel |
|---|---|---|
| Konto | `core.account` | CORE |
| Rola | `core.role` | CORE |
| RolaKonta | `core.account_role` | CORE |
| Sesja | `core.session` | CORE |
| Konfiguracja | `core.setting` | CORE |
| Zdarzenie | `core.audit_event` | CORE |
| Powiadomienie | `core.notification` | CORE |
| Raport | `core.report` | CORE |
| Lotnisko | `flights.airport` | M1 |
| LiniaLotnicza | `flights.airline` | M1 |
| Samolot | `flights.aircraft` | M1 |
| Lot | `flights.flight` | M1 |
| Terminal | `flights.terminal` | M1 |
| Zasob | `flights.resource` | M1 |
| PrzydzialZasobu | `flights.resource_allocation` | M1 |
| HistoriaLotu | `flights.flight_history` | M1 |
| ZgodaATC | `flights.atc_clearance` | M1 |
| Pasazer | `reservations.passenger` | M2 |
| Kontakt | `reservations.passenger_contact` | M2 |
| Rezerwacja | `reservations.reservation` | M2 |
| Uczestnik | `reservations.participant` | M2 |
| Bilet | `reservations.ticket` | M2 |
| Platnosc | `reservations.payment` | M2 |
| Miejsce | `checkin.seat` | M3 |
| PrzydzialMiejsca | `checkin.seat_assignment` | M3 |
| Odprawa | `checkin.check_in` | M3 |
| KartaPokladowa | `checkin.boarding_pass` | M3 |
| Wejscie | `checkin.boarding_record` | M3 |
| Przeplyw | `checkin.passenger_flow` | M3 |
| OperacjaNaziemna | `baggage.ground_operation` | M4 |
| UzycieSprzetu | `baggage.equipment_usage` | M4 |
| Bagaz | `baggage.baggage` | M4 |
| Etykieta | `baggage.baggage_tag` | M4 |
| RuchBagazu | `baggage.baggage_movement` | M4 |
| SprawaBagazu | `baggage.baggage_case` | M4 |
| Dzial | `staff.department` | M5 |
| Pracownik | `staff.employee` | M5 |
| Zmiana | `staff.shift` | M5 |
| Wyposazenie | `staff.equipment` | M5 |
| Zadanie | `staff.task` | M5 |
| PrzydzialPracy | `staff.task_assignment` | M5 |
| Usterka | `staff.fault` | M5 |
| Przeglad | `staff.inspection` | M5 |
| Incydent | `security.incident` | M6 |
| Interwencja | `security.intervention` | M6 |
| Przepustka | `security.access_permission` | M6 |
| Usluga | `security.airport_service` | M6 |
| Zamowienie | `security.service_order` | M6 |
| Parking | `security.parking` | M6 |
| RezerwacjaParkingu | `security.parking_reservation` | M6 |
| Reklamacja | `security.complaint` | M6 |

Najczęstsze pułapki:

- **Uczestnik** (`participant`) to pasażer w konkretnej rezerwacji. Odprawa, fotel, bilet i bagaż wskazują uczestnika, a nie pasażera.
- **Przydział zasobu** zapisuje M1. M3 zmienia bramkę i stanowisko przez `FlightsApi.allocate`.
- **Stan techniczny zasobu** wynika z usterek w M5 (`StaffApi.unavailableResourceIds`).
- **Fotele** należą do M3, a pula sprzedaży do M2. M2 porównuje liczbę uczestników z `FlightView.capacity`.
- **Statusy** są enumami w pakietach `api`. Kolumna w bazie odrzuca inne wartości.
