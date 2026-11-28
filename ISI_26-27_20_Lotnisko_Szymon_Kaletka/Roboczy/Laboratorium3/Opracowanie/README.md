# Laboratorium 3. Zintegrowany System Obsługi Lotniska

Modele struktury, danych i zachowania systemu. Repozytorium źródłowe w wersji `2a60ca52cdfd`.

[Sprawozdanie PDF](Laboratorium-3.pdf) · [Źródło LaTeX](Laboratorium-3.tex) · [Rysunki dla pdfLaTeX](Rysunki-Lab3.pdf) · [Pełny diagram UML](diagramy/UML-calosc.svg) · [Pełny diagram ER](diagramy/ER-calosc.svg)

**Zespół projektowy** — Szymon Kaletka (kierownik projektu), Kacper Putyra, Daniel Ziobroń, Kacper Madziar, Karol Wójcik, Paweł Śmietana i Radosław Podgórski.

[Konta kontrybutorów](https://github.com/SzymekK-lab/Airport-/graphs/contributors) — SzymekK-lab, Silkworm-creator, VkareGit, rpod22, malywojcik, Zioberus, Kanter217.

## Laboratorium 3

### Zakres i sposób odczytu

#### Podstawa opracowania

Punktem wyjścia jest diagram 25 klas z Laboratorium 3. Rozszerzenie wprowadza obiekty wymagane przez przypadki użycia, m.in. uczestnika rezerwacji, próbę płatności, zapis wejścia, reklamację i powiadomienie. Nazwy operacji opisują proponowane kontrakty projektowe.

#### Identyfikatory wymagań i scenariuszy

Laboratoria 1–3 używają wspólnych oznaczeń UC01–UC40. Dla każdego wymagania WF-001–WF-063 rozdział 06 podaje scenariusze z SRS 1.2. Oddzielna kolumna pozwala odczytać starsze dokumenty według numeracji SRS 1.1.

#### Poziom szczegółowości

Rozdział 03 śledzi kilka procesów od początku do końca. Rozdział 04 przedstawia poszczególne przypadki użycia, a aneks zawiera osobny diagram dla każdej z 91 historii HU z Laboratorium 1. Identyfikatory S i I oznaczają scenariusze nazwane na potrzeby tego opracowania.

#### Źródła edytowalne

W katalogu diagramy każdy rysunek ma własny plik PlantUML i wektorowe odwzorowanie SVG. Pliki UML-calosc i ER-calosc łączą widoki w jeden model. Podział na strony służy czytaniu i drukowaniu.

### Spis treści

- [01  /  Model klas UML](#rozdzial-01) (s. 4)
- [02  /  Model danych ER](#rozdzial-02) (s. 40)
- [Przepływ danych i SQL](#przeplyw) (s. 62)
- [03  /  Przebiegi przekrojowe](#rozdzial-03) (s. 66)
- [04  /  Przypadki użycia](#rozdzial-04) (s. 75)
- [05  /  Scenariusze uzupełniające](#rozdzial-05) (s. 115)
- [06  /  Powiązania ze źródłami](#rozdzial-06) (s. 125)
- [Aneks  /  Historie użytkowników](#rozdzial-aneks) (s. 131)

<a id="rozdzial-01"></a>

## 01  /  Model klas UML

### Od obiektów projektu do modelu klas

#### Konto, pasażer i rola

Uzytkownik ze szkicu odpowiada klasie Konto. Pasazer ma opcjonalne konto, dzięki czemu nabywca może rezerwować podróż współpasażerowi. Konto pracownika wskazuje Pracownik. Administrator jest rolą przypisaną do konta. Ten zapis obsługuje zmiany uprawnień bez zmiany tożsamości osoby.

#### Rezerwacja, uczestnik i bilet

Rezerwacja ma nabywcę, jeden lot i co najmniej jednego Uczestnika. Uczestnik jest związkiem konkretnego pasażera z rezerwacją. Na tym poziomie przydziela się miejsce i wykonuje odprawę. Bilet jest wydawany po potwierdzeniu płatności.

#### Odpowiedzialność klas

Klasy dziedzinowe opisują stan i operacje na tym stanie. Klasy usług koordynują przebiegi, np. Rozliczenia przetwarzają wynik operatora. Zależność przerywaną czyta się od wywołującego do dostawcy. Na diagramach sekwencji zwrot ma linię przerywaną.

#### Interpretacja widoków

Przy końcu asocjacji widnieje liczba dopuszczalnych obiektów. Pełny romb wskazuje właściciela części, pusty trójkąt kieruje do nadklasy. Szare prostokąty odsyłają do klas rozwiniętych na innych stronach. Znaki + i − oznaczają widoczność publiczną i prywatną.

### Podroz-UML · Struktura podróży pasażera

Widok główny  ·  związki między obiektami

Nabywca rezerwacji może być jednym z kilku podróżnych. Ścieżka od uczestnika przez odprawę i kartę do wejścia na pokład pozwala ustalić, kto rzeczywiście wszedł na pokład.

![Podroz-UML · Struktura podróży pasażera](diagramy/Podroz-UML.svg)

[Źródło PlantUML](diagramy/Podroz-UML.puml)

### TYP · Typy zasobów lotniskowych

Dziedziczenie  ·  wspólne planowanie zasobów

Bramka, pas startowy, stanowisko odprawy i stanowisko postojowe dziedziczą kod, stan oraz powiązanie z lotniskiem. W bazie odpowiada im jedna encja Zasob z wyróżnikiem typ.

![TYP · Typy zasobów lotniskowych](diagramy/TYP.svg)

[Źródło PlantUML](diagramy/TYP.puml)

### K01 · Konta i uprawnienia

K01   /   Konto  ·  Rola  ·  RolaKonta

Konta i role wspierają rejestrację oraz kontrolę dostępu. Jedna rola może należeć do wielu kont.

![K01 · Konta i uprawnienia](diagramy/K01.svg)

[Źródło PlantUML](diagramy/K01.puml)

### K02 · Konta i uprawnienia

K02   /   Sesja  ·  Konfiguracja  ·  Zdarzenie

Sesja wiąże token z kontem. Zmiany konfiguracji i wpisy dziennika zachowują dane potrzebne do audytu.

![K02 · Konta i uprawnienia](diagramy/K02.svg)

[Źródło PlantUML](diagramy/K02.puml)

### K03 · Sieć połączeń i infrastruktura

K03   /   Lotnisko  ·  LiniaLotnicza  ·  Samolot

Przewoźnik prowadzi flotę. Lotnisko występuje w dwóch rolach w planie lotu, jako port wylotu lub przylotu.

![K03 · Sieć połączeń i infrastruktura](diagramy/K03.svg)

[Źródło PlantUML](diagramy/K03.puml)

### K04 · Sieć połączeń i infrastruktura

K04   /   Lot  ·  Terminal  ·  Zasob

Lot korzysta z rozkładu i floty. Terminal grupuje zasoby pasażerskie, a pas startowy może należeć bezpośrednio do lotniska.

![K04 · Sieć połączeń i infrastruktura](diagramy/K04.svg)

[Źródło PlantUML](diagramy/K04.puml)

### K05 · Sieć połączeń i infrastruktura

K05   /   PrzydzialZasobu  ·  HistoriaLotu  ·  ZgodaATC

Przydział dotyczy określonego przedziału czasu. Historia lotu i zgoda ATC zachowują autora i moment decyzji.

![K05 · Sieć połączeń i infrastruktura](diagramy/K05.svg)

[Źródło PlantUML](diagramy/K05.puml)

### K06 · Rezerwacja i sprzedaż

K06   /   Pasazer  ·  Kontakt  ·  Rezerwacja

Profil pasażera i kontakt mogą istnieć niezależnie od pojedynczego zakupu. PNR wskazuje jedną rezerwację.

![K06 · Rezerwacja i sprzedaż](diagramy/K06.svg)

[Źródło PlantUML](diagramy/K06.puml)

### K07 · Rezerwacja i sprzedaż

K07   /   Uczestnik  ·  Bilet  ·  Platnosc

Uczestnik wskazuje osobę w rezerwacji. Próby płatności dotyczą całej rezerwacji, a bilet jednego uczestnika.

![K07 · Rezerwacja i sprzedaż](diagramy/K07.svg)

[Źródło PlantUML](diagramy/K07.puml)

### K08 · Odprawa i boarding

K08   /   Miejsce  ·  PrzydzialMiejsca  ·  Odprawa

Ten sam numer miejsca może wystąpić na wielu lotach. Odprawa korzysta z przydziału konkretnego uczestnika i lotu.

![K08 · Odprawa i boarding](diagramy/K08.svg)

[Źródło PlantUML](diagramy/K08.puml)

### K09 · Odprawa i boarding

K09   /   KartaPokladowa  ·  Wejscie  ·  Przeplyw

Karta umożliwia jedno zarejestrowane wejście. Dane o przepływie opisują stan strefy terminala w danej chwili.

![K09 · Odprawa i boarding](diagramy/K09.svg)

[Źródło PlantUML](diagramy/K09.puml)

### K10 · Bagaż i operacje naziemne

K10   /   Bagaz  ·  Etykieta  ·  RuchBagazu

Bagaż wskazuje uczestnika podróży. Etykieta identyfikuje sztukę, a wpisy ruchu odtwarzają kolejne etapy jej obsługi.

![K10 · Bagaż i operacje naziemne](diagramy/K10.svg)

[Źródło PlantUML](diagramy/K10.puml)

### K11 · Bagaż i operacje naziemne

K11   /   SprawaBagazu  ·  OperacjaNaziemna  ·  UzycieSprzetu

Sprawa bagażowa gromadzi przebieg poszukiwania. Operacja naziemna wskazuje lot i może wymagać użycia sprzętu.

![K11 · Bagaż i operacje naziemne](diagramy/K11.svg)

[Źródło PlantUML](diagramy/K11.puml)

### K12 · Kadry i utrzymanie

K12   /   Dzial  ·  Pracownik  ·  Zmiana

Dział grupuje pracowników. Zmiana zapisuje okres pracy lub nieobecności, używany przy planowaniu przydziałów.

![K12 · Kadry i utrzymanie](diagramy/K12.svg)

[Źródło PlantUML](diagramy/K12.puml)

### K13 · Kadry i utrzymanie

K13   /   Zadanie  ·  PrzydzialPracy  ·  Wyposazenie

Przydział pracy łączy pracownika z zadaniem w konkretnym okresie. Wyposażenie opisuje zasób techniczny i jego położenie.

![K13 · Kadry i utrzymanie](diagramy/K13.svg)

[Źródło PlantUML](diagramy/K13.puml)

### K14 · Kadry i utrzymanie

K14   /   Usterka  ·  Przeglad

Usterka może dotyczyć wyposażenia lub zasobu lotniska. Przegląd łączy urządzenie z terminem oraz wynikiem inspekcji.

![K14 · Kadry i utrzymanie](diagramy/K14.svg)

[Źródło PlantUML](diagramy/K14.puml)

### K15 · Bezpieczeństwo i usługi

K15   /   Incydent  ·  Interwencja  ·  Przepustka

Incydent może dotyczyć lotu, pasażera lub zasobu. Interwencje przechowują kolejne działania, a przepustki wyznaczają dostęp do stref.

![K15 · Bezpieczeństwo i usługi](diagramy/K15.svg)

[Źródło PlantUML](diagramy/K15.puml)

### K16 · Bezpieczeństwo i usługi

K16   /   Usluga  ·  Zamowienie  ·  Parking

Zamówienie wiąże usługę z rezerwacją podróży. Parking określa pojemność, z której korzystają rezerwacje miejsc.

![K16 · Bezpieczeństwo i usługi](diagramy/K16.svg)

[Źródło PlantUML](diagramy/K16.puml)

### K17 · Bezpieczeństwo i usługi

K17   /   RezerwacjaParkingu  ·  Reklamacja

RezerwacjaParkingu rozszerza zamówienie o miejsce parkingowe. Reklamacja może wskazywać konkretną rezerwację, lot lub bagaż.

![K17 · Bezpieczeństwo i usługi](diagramy/K17.svg)

[Źródło PlantUML](diagramy/K17.puml)

### K18 · Komunikacja i analizy

K18   /   Powiadomienie  ·  Raport

Powiadomienie zachowuje adresata i stan dostawy. Raport przechowuje wybór zakresu i filtrów, z których wylicza się zestawienie.

![K18 · Komunikacja i analizy](diagramy/K18.svg)

[Źródło PlantUML](diagramy/K18.puml)

### A01 · Analityka

A01   /   Klasa usługi aplikacyjnej

Operacje publiczne obsługują żądania aktorów lub innych usług. Strzałki wskazują klasy i interfejsy używane w przebiegach.

![A01 · Analityka](diagramy/A01.svg)

[Źródło PlantUML](diagramy/A01.puml)

### A02 · Kadry

A02   /   Klasa usługi aplikacyjnej

Operacje publiczne obsługują żądania aktorów lub innych usług. Strzałki wskazują klasy i interfejsy używane w przebiegach.

![A02 · Kadry](diagramy/A02.svg)

[Źródło PlantUML](diagramy/A02.puml)

### A03 · Komunikacja

A03   /   Klasa usługi aplikacyjnej

Operacje publiczne obsługują żądania aktorów lub innych usług. Strzałki wskazują klasy i interfejsy używane w przebiegach.

![A03 · Komunikacja](diagramy/A03.svg)

[Źródło PlantUML](diagramy/A03.puml)

### A04 · Konta

A04   /   Klasa usługi aplikacyjnej

Operacje publiczne obsługują żądania aktorów lub innych usług. Strzałki wskazują klasy i interfejsy używane w przebiegach.

![A04 · Konta](diagramy/A04.svg)

[Źródło PlantUML](diagramy/A04.puml)

### A05 · Naziemna

A05   /   Klasa usługi aplikacyjnej

Operacje publiczne obsługują żądania aktorów lub innych usług. Strzałki wskazują klasy i interfejsy używane w przebiegach.

![A05 · Naziemna](diagramy/A05.svg)

[Źródło PlantUML](diagramy/A05.puml)

### A06 · ObslugaBagazu

A06   /   Klasa usługi aplikacyjnej

Operacje publiczne obsługują żądania aktorów lub innych usług. Strzałki wskazują klasy i interfejsy używane w przebiegach.

![A06 · ObslugaBagazu](diagramy/A06.svg)

[Źródło PlantUML](diagramy/A06.puml)

### A07 · ObslugaPodrozy

A07   /   Klasa usługi aplikacyjnej

Operacje publiczne obsługują żądania aktorów lub innych usług. Strzałki wskazują klasy i interfejsy używane w przebiegach.

![A07 · ObslugaPodrozy](diagramy/A07.svg)

[Źródło PlantUML](diagramy/A07.puml)

### A08 · ObslugaTerminala

A08   /   Klasa usługi aplikacyjnej

Operacje publiczne obsługują żądania aktorów lub innych usług. Strzałki wskazują klasy i interfejsy używane w przebiegach.

![A08 · ObslugaTerminala](diagramy/A08.svg)

[Źródło PlantUML](diagramy/A08.puml)

### A09 · Ochrona

A09   /   Klasa usługi aplikacyjnej

Operacje publiczne obsługują żądania aktorów lub innych usług. Strzałki wskazują klasy i interfejsy używane w przebiegach.

![A09 · Ochrona](diagramy/A09.svg)

[Źródło PlantUML](diagramy/A09.puml)

### A10 · PlanLotow

A10   /   Klasa usługi aplikacyjnej

Operacje publiczne obsługują żądania aktorów lub innych usług. Strzałki wskazują klasy i interfejsy używane w przebiegach.

![A10 · PlanLotow](diagramy/A10.svg)

[Źródło PlantUML](diagramy/A10.puml)

### A11 · Rozliczenia

A11   /   Klasa usługi aplikacyjnej

Operacje publiczne obsługują żądania aktorów lub innych usług. Strzałki wskazują klasy i interfejsy używane w przebiegach.

![A11 · Rozliczenia](diagramy/A11.svg)

[Źródło PlantUML](diagramy/A11.puml)

### A12 · Sprzedaz

A12   /   Klasa usługi aplikacyjnej

Operacje publiczne obsługują żądania aktorów lub innych usług. Strzałki wskazują klasy i interfejsy używane w przebiegach.

![A12 · Sprzedaz](diagramy/A12.svg)

[Źródło PlantUML](diagramy/A12.puml)

### A13 · Terminalowy

A13   /   Klasa usługi aplikacyjnej

Operacje publiczne obsługują żądania aktorów lub innych usług. Strzałki wskazują klasy i interfejsy używane w przebiegach.

![A13 · Terminalowy](diagramy/A13.svg)

[Źródło PlantUML](diagramy/A13.puml)

### A14 · Utrzymanie

A14   /   Klasa usługi aplikacyjnej

Operacje publiczne obsługują żądania aktorów lub innych usług. Strzałki wskazują klasy i interfejsy używane w przebiegach.

![A14 · Utrzymanie](diagramy/A14.svg)

[Źródło PlantUML](diagramy/A14.puml)

### API · Interfejsy zewnętrzne

Granice systemu  ·  operacje wywoływane przez aplikację

Operator potwierdza lub odrzuca próbę płatności. Dostawca przekazuje komunikaty, drukarka przyjmuje kod etykiety, a monitor dostarcza stan usług.

![API · Interfejsy zewnętrzne](diagramy/API.svg)

[Źródło PlantUML](diagramy/API.puml)

<a id="rozdzial-02"></a>

## 02  /  Model danych ER

### Jak czytać relacyjny model danych

#### Klucze i liczności

Każda encja ma klucz główny id typu UUID. FK wskazuje id encji na drugim końcu relacji. UK oznacza unikalność pojedynczego pola. Gwiazdka przy polu oznacza wartość wymaganą. Kółko dopuszcza zero, kreska oznacza jeden, a trójząb wiele rekordów.

#### Identyfikacja i historia

Każdy rekord ma niezależny klucz główny, dlatego związki w ER są nieidentyfikujące. Stan bieżący służy do podejmowania decyzji, wpisy HistoriaLotu, Interwencja, Zdarzenie i RuchBagazu zachowują przebieg. Obowiązujące powiązania historyczne blokują fizyczne usuwanie rekordu.

#### Własność danych

M1 zarządza lotami i przydziałem zasobów, M2 rezerwacjami i płatnościami, M3 odprawą i boardingiem, M4 bagażem i operacjami, M5 personelem i utrzymaniem, M6 bezpieczeństwem i usługami. CORE obsługuje konta i role. Komunikacja między modułami używa identyfikatorów oraz interfejsów właścicieli.

#### Odczyty i zapisy

Współpraca aktora lub usługi z obiektem na diagramie opisuje operację logiczną. Odczyt raportowy korzysta z widoku właściciela danych. M3 może zgłosić zmianę bramki do M1 i M5. Pomiędzy modułami stan zmienia usługa odpowiedzialna za dany obiekt.

### Podroz-ER · Klucze łączące etapy podróży

Widok główny  ·  notacja Crow’s Foot

Widok orientacyjny pokazuje przebieg od lotu i rezerwacji do odprawy, bagażu i wejścia. Następne arkusze rozwijają atrybuty, klucze oraz pozostałe tabele.

![Podroz-ER · Klucze łączące etapy podróży](diagramy/Podroz-ER.svg)

[Źródło PlantUML](diagramy/Podroz-ER.puml)

### ER01 · Konta i uprawnienia

ER01   /   Konto  ·  Rola  ·  RolaKonta

Konta i role wspierają rejestrację oraz kontrolę dostępu. Jedna rola może należeć do wielu kont.

![ER01 · Konta i uprawnienia](diagramy/ER01.svg)

[Źródło PlantUML](diagramy/ER01.puml)

### ER02 · Konta i uprawnienia

ER02   /   Sesja  ·  Konfiguracja  ·  Zdarzenie

Sesja wiąże token z kontem. Zmiany konfiguracji i wpisy dziennika zachowują dane potrzebne do audytu.

![ER02 · Konta i uprawnienia](diagramy/ER02.svg)

[Źródło PlantUML](diagramy/ER02.puml)

### ER03 · Sieć połączeń i infrastruktura

ER03   /   Lotnisko  ·  LiniaLotnicza  ·  Samolot

Przewoźnik prowadzi flotę. Lotnisko występuje w dwóch rolach w planie lotu, jako port wylotu lub przylotu.

![ER03 · Sieć połączeń i infrastruktura](diagramy/ER03.svg)

[Źródło PlantUML](diagramy/ER03.puml)

### ER04 · Sieć połączeń i infrastruktura

ER04   /   Lot  ·  Terminal  ·  Zasob

Lot korzysta z rozkładu i floty. Terminal grupuje zasoby pasażerskie, a pas startowy może należeć bezpośrednio do lotniska.

![ER04 · Sieć połączeń i infrastruktura](diagramy/ER04.svg)

[Źródło PlantUML](diagramy/ER04.puml)

### ER05 · Sieć połączeń i infrastruktura

ER05   /   PrzydzialZasobu  ·  HistoriaLotu  ·  ZgodaATC

Przydział dotyczy określonego przedziału czasu. Historia lotu i zgoda ATC zachowują autora i moment decyzji.

![ER05 · Sieć połączeń i infrastruktura](diagramy/ER05.svg)

[Źródło PlantUML](diagramy/ER05.puml)

### ER06 · Rezerwacja i sprzedaż

ER06   /   Pasazer  ·  Kontakt  ·  Rezerwacja

Profil pasażera i kontakt mogą istnieć niezależnie od pojedynczego zakupu. PNR wskazuje jedną rezerwację.

![ER06 · Rezerwacja i sprzedaż](diagramy/ER06.svg)

[Źródło PlantUML](diagramy/ER06.puml)

### ER07 · Rezerwacja i sprzedaż

ER07   /   Uczestnik  ·  Bilet  ·  Platnosc

Uczestnik wskazuje osobę w rezerwacji. Próby płatności dotyczą całej rezerwacji, a bilet jednego uczestnika.

![ER07 · Rezerwacja i sprzedaż](diagramy/ER07.svg)

[Źródło PlantUML](diagramy/ER07.puml)

### ER08 · Odprawa i boarding

ER08   /   Miejsce  ·  PrzydzialMiejsca  ·  Odprawa

Ten sam numer miejsca może wystąpić na wielu lotach. Odprawa korzysta z przydziału konkretnego uczestnika i lotu.

![ER08 · Odprawa i boarding](diagramy/ER08.svg)

[Źródło PlantUML](diagramy/ER08.puml)

### ER09 · Odprawa i boarding

ER09   /   KartaPokladowa  ·  Wejscie  ·  Przeplyw

Karta umożliwia jedno zarejestrowane wejście. Dane o przepływie opisują stan strefy terminala w danej chwili.

![ER09 · Odprawa i boarding](diagramy/ER09.svg)

[Źródło PlantUML](diagramy/ER09.puml)

### ER10 · Bagaż i operacje naziemne

ER10   /   Bagaz  ·  Etykieta  ·  RuchBagazu

Bagaż wskazuje uczestnika podróży. Etykieta identyfikuje sztukę, a wpisy ruchu odtwarzają kolejne etapy jej obsługi.

![ER10 · Bagaż i operacje naziemne](diagramy/ER10.svg)

[Źródło PlantUML](diagramy/ER10.puml)

### ER11 · Bagaż i operacje naziemne

ER11   /   SprawaBagazu  ·  OperacjaNaziemna  ·  UzycieSprzetu

Sprawa bagażowa gromadzi przebieg poszukiwania. Operacja naziemna wskazuje lot i może wymagać użycia sprzętu.

![ER11 · Bagaż i operacje naziemne](diagramy/ER11.svg)

[Źródło PlantUML](diagramy/ER11.puml)

### ER12 · Kadry i utrzymanie

ER12   /   Dzial  ·  Pracownik  ·  Zmiana

Dział grupuje pracowników. Zmiana zapisuje okres pracy lub nieobecności, używany przy planowaniu przydziałów.

![ER12 · Kadry i utrzymanie](diagramy/ER12.svg)

[Źródło PlantUML](diagramy/ER12.puml)

### ER13 · Kadry i utrzymanie

ER13   /   Zadanie  ·  PrzydzialPracy  ·  Wyposazenie

Przydział pracy łączy pracownika z zadaniem w konkretnym okresie. Wyposażenie opisuje zasób techniczny i jego położenie.

![ER13 · Kadry i utrzymanie](diagramy/ER13.svg)

[Źródło PlantUML](diagramy/ER13.puml)

### ER14 · Kadry i utrzymanie

ER14   /   Usterka  ·  Przeglad

Usterka może dotyczyć wyposażenia lub zasobu lotniska. Przegląd łączy urządzenie z terminem oraz wynikiem inspekcji.

![ER14 · Kadry i utrzymanie](diagramy/ER14.svg)

[Źródło PlantUML](diagramy/ER14.puml)

### ER15 · Bezpieczeństwo i usługi

ER15   /   Incydent  ·  Interwencja  ·  Przepustka

Incydent może dotyczyć lotu, pasażera lub zasobu. Interwencje przechowują kolejne działania, a przepustki wyznaczają dostęp do stref.

![ER15 · Bezpieczeństwo i usługi](diagramy/ER15.svg)

[Źródło PlantUML](diagramy/ER15.puml)

### ER16 · Bezpieczeństwo i usługi

ER16   /   Usluga  ·  Zamowienie  ·  Parking

Zamówienie wiąże usługę z rezerwacją podróży. Parking określa pojemność, z której korzystają rezerwacje miejsc.

![ER16 · Bezpieczeństwo i usługi](diagramy/ER16.svg)

[Źródło PlantUML](diagramy/ER16.puml)

### ER17 · Bezpieczeństwo i usługi

ER17   /   RezerwacjaParkingu  ·  Reklamacja

RezerwacjaParkingu rozszerza zamówienie o miejsce parkingowe. Reklamacja może wskazywać konkretną rezerwację, lot lub bagaż.

![ER17 · Bezpieczeństwo i usługi](diagramy/ER17.svg)

[Źródło PlantUML](diagramy/ER17.puml)

### ER18 · Komunikacja i analizy

ER18   /   Powiadomienie  ·  Raport

Powiadomienie zachowuje adresata i stan dostawy. Raport przechowuje wybór zakresu i filtrów, z których wylicza się zestawienie.

![ER18 · Komunikacja i analizy](diagramy/ER18.svg)

[Źródło PlantUML](diagramy/ER18.puml)

### Reguły spójności sprzedaży i odprawy

#### R01. Tożsamość i uczestnictwo

Unikalne są znormalizowany e-mail, PNR, numer biletu, identyfikator transakcji, token QR i kod etykiety. UNIQUE(rezerwacjaId, pasazerId) wyklucza ponowne dodanie tej samej osoby. Rezerwację oraz co najmniej jednego uczestnika zapisuje się wspólnie.

#### R02. Pula miejsc

Utworzenie rezerwacji blokuje pulę lotu i porównuje liczbę aktywnych uczestników z pojemnością samolotu. UNIQUE(samolotId, numer) identyfikuje miejsce w samolocie. Dla aktywnych przydziałów obowiązują UNIQUE(lotId, miejsceId) i UNIQUE(uczestnikId). Zwolnienie usuwa przydział z aktywnej puli.

#### R03. Zgodność lotu i podróżnego

Lot przydziału miejsca musi zgadzać się z lotem rezerwacji uczestnika. Samolot miejsca musi być przypisany do tego lotu. Odprawa i jej przydział muszą wskazywać tego samego uczestnika. Bagaż z podaną odprawą dziedziczy lot przez tego samego uczestnika.

#### R04. Płatność i boarding

Kwoty przechowuje się dziesiętnie z walutą. Potwierdzenie transakcji weryfikuje kwotę i walutę. Zaksięgowanie, wystawienie biletów i potwierdzenie rezerwacji są atomowe. Jedna ukończona odprawa daje jedną kartę. Wejście wymaga aktywnej karty i właściwego lotu oraz bramki. Jej zużycie i zapis wejścia stanowią jedną transakcję.

### Reguły zasobów, uprawnień i historii

#### R05. Przedziały czasu

Daty spełniają od < do. Aktywne przydziały tego samego zasobu lub samolotu nie mogą się nakładać. Dla PostgreSQL można zastosować ograniczenie wykluczające nakładanie przedziałów [od, do). Ten sam warunek obowiązuje przy rezerwacji miejsca parkingowego.

#### R06. Kadry i dostęp

UNIQUE(kontoId, rolaId) dotyczy RolaKonta. Każde konto pracownicze ma przynajmniej jedną rolę. Przydział pracy mieści się w okresie dostępności, uwzględnia nieobecność i kwalifikacje. Aktywne sesje tracą ważność po wylogowaniu lub dezaktywacji konta.

#### R07. Stan i audyt

Zmiany lotu i incydentu zapisują poprzedni lub wynikowy stan wraz z czasem i autorem. Zmiana bieżącego stanu i zapis historii są jedną operacją. Zdarzenie identyfikuje konto lub proces. Kontrola dostępu wyprzedza każdą operację chronioną.

#### R08. Powtórzenia i dane źródłowe

UNIQUE(odbiorcaId, kluczZdarzenia) zabezpiecza zlecenie wysyłki. Ponowienie wydruku zachowuje kod bagażu. Raport sumuje tylko zaksięgowane wpływy i zwroty, osobno dla każdej waluty. Anulowanie i wygaśnięcie rezerwacji zwalniają pulę lotu i aktywne miejsca.

<a id="przeplyw"></a>

## Przepływ danych i SQL

### Przeplyw-system · Od żądania do zapisu

Przykład rezerwacji · UC07 · WF-008, WF-011

Strzałki wskazują kierunek przekazania danych. Panel wysyła dane podróżnych i identyfikator lotu. CORE potwierdza dostęp, a usługa Sprzedaz sprawdza pulę miejsc. Rezerwację i jej uczestników zapisuje w jednej transakcji. PNR wraca do panelu po zatwierdzeniu zapisu.

![Od żądania do zapisu](diagramy/Przeplyw-system.svg)

[Źródło PlantUML](diagramy/Przeplyw-system.puml)

### Przeplyw-moduly · Wymiana danych między modułami

Moduł wysyłający → odbiorca · wybrane dane operacyjne

Strzałki opisują przepływ informacji biznesowej przez interfejsy usług. Wszystkie moduły korzystają ze wspólnej bazy PostgreSQL. Zmianę stanu zapisuje właściciel danych. Panel dyrektora zestawia odczyty z sześciu modułów.

![Wymiana danych między modułami](diagramy/Przeplyw-moduly.svg)

[Źródło PlantUML](diagramy/Przeplyw-moduly.puml)

### Jak klasy łączą się z tabelami

#### Lot, rezerwacja i podróżni

M1 udostępnia identyfikator lotu. M2 zapisuje Rezerwacja.lotId → Lot.id oraz po jednym Uczestnik.rezerwacjaId → Rezerwacja.id dla każdego podróżnego. Rezerwacja.nabywcaId wskazuje kupującego, a Uczestnik.pasazerId osobę podróżującą. Jedna osoba może kupić bilet dla kilku innych osób.

#### Płatność i bilet

Rozliczenia zapisują próbę płatności dla całej rezerwacji (Platnosc.rezerwacjaId). Po potwierdzeniu operatora aktualizują rezerwację i wydają bilet każdemu uczestnikowi. Unikalny Bilet.uczestnikId chroni przed podwójnym wystawieniem biletu po ponowieniu komunikatu.

#### Odprawa, bagaż i boarding

M3 wiąże odprawę z uczestnikiem i przydziałem miejsca. KartaPokladowa.odprawaId wskazuje odprawę, a Wejscie.kartaId zużytą kartę. M4 przechowuje oddzielny rekord Bagaz dla każdej sztuki. Bagaz.uczestnikId wskazuje podróżnego także przed zakończeniem odprawy.

#### Przykład odczytu

Dla jednego PNR raport zwraca po jednym wierszu na uczestnika. Po rezerwacji pola biletu, karty i wejścia mogą być puste. Po skanie karty pojawia się czas wejścia. Osobne zliczanie bagażu zachowuje liczbę wierszy również wtedy, gdy pasażer nadał kilka sztuk.

### SQL · Stan podróży według PNR

Zapytanie odczytowe PostgreSQL. Parametr $1 oznacza PNR przekazany przez aplikację. JOIN wybiera podróżnych rezerwacji, a LEFT JOIN zachowuje ich w wyniku na każdym etapie podróży.

```sql
SELECT u.id AS uczestnik, l.numer AS lot, r.pnr,
       p.imie, p.nazwisko, b.numer AS bilet,
       o.status AS odprawa, k.numer AS karta, w.czas AS wejscie,
       (SELECT count(*) FROM "Bagaz" g
        WHERE g."uczestnikId" = u.id) AS sztuki_bagazu
FROM "Rezerwacja" r
JOIN "Lot" l           ON l.id = r."lotId"
JOIN "Uczestnik" u     ON u."rezerwacjaId" = r.id
JOIN "Pasazer" p       ON p.id = u."pasazerId"
LEFT JOIN "Bilet" b          ON b."uczestnikId" = u.id
LEFT JOIN "Odprawa" o        ON o."uczestnikId" = u.id
LEFT JOIN "KartaPokladowa" k ON k."odprawaId" = o.id
LEFT JOIN "Wejscie" w        ON w."kartaId" = k.id
WHERE r.pnr = $1
ORDER BY p.nazwisko, p.imie, u.id;
```

[Plik SQL](Stan-podrozy.sql)

<a id="rozdzial-03"></a>

## 03  /  Przebiegi przekrojowe

### PU-01 · Rezerwacja i płatność

PU-01   /   Pasażer   ·   UC06, UC07, UC10

Płatność potwierdza zakup po utworzeniu rezerwacji. Niepowodzenie pozostawia ją nieopłaconą.

![PU-01 · Rezerwacja i płatność](diagramy/PU-01.svg)

[Źródło PlantUML](diagramy/PU-01.puml)

### PU-02 · Odprawa online i karta pokładowa

PU-02   /   Pasażer   ·   UC09, UC11, UC12

Wybór miejsca, zakończenie odprawy i pobranie karty dotyczą tego samego uczestnika rezerwacji.

![PU-02 · Odprawa online i karta pokładowa](diagramy/PU-02.svg)

[Źródło PlantUML](diagramy/PU-02.puml)

### PU-03 · Odprawa stanowiskowa z bagażem

PU-03   /   Pracownik odprawy   ·   UC14, UC15, UC16, UC17

Pracownik weryfikuje dokument. Przyjęcie bagażu jest możliwe po spełnieniu warunków odprawy.

![PU-03 · Odprawa stanowiskowa z bagażem](diagramy/PU-03.svg)

[Źródło PlantUML](diagramy/PU-03.puml)

### PU-04 · Zmiana statusu lotu i powiadomienie

PU-04   /   Kontroler ruchu lotniczego   ·   UC21, UC35

Zapis statusu oraz wysyłka są rozdzielone. Przejściowy błąd dostawcy uruchamia ponowienie.

![PU-04 · Zmiana statusu lotu i powiadomienie](diagramy/PU-04.svg)

[Źródło PlantUML](diagramy/PU-04.puml)

### PU-05 · Obsługa incydentu bezpieczeństwa

PU-05   /   Pracownik bezpieczeństwa   ·   UC31, UC35

Dyżurny klasyfikuje zdarzenie, wyznacza prowadzącego i prowadzi dziennik podjętych działań.

![PU-05 · Obsługa incydentu bezpieczeństwa](diagramy/PU-05.svg)

[Źródło PlantUML](diagramy/PU-05.puml)

### I01 · Podróż pasażera i obsługa lotu

I01   /   Specyfikacja integracji, rozdziały 5 i 7

Od utworzenia lotu do zamknięcia operacji kolejne zespoły korzystają ze wspólnych identyfikatorów. Uczestnicy wykonują kroki w granicach swoich ról.

![I01 · Podróż pasażera i obsługa lotu](diagramy/I01.svg)

[Źródło PlantUML](diagramy/I01.puml)

### I02 · Odwołanie lotu

I02   /   Specyfikacja integracji, rozdziały 5 i 7

M1 odwołuje lot. Właściciele rezerwacji i odpraw zatrzymują sprzedaż oraz obsługę na podstawie nowego statusu.

![I02 · Odwołanie lotu](diagramy/I02.svg)

[Źródło PlantUML](diagramy/I02.puml)

### I03 · Niedostępność bramki

I03   /   Specyfikacja integracji, rozdziały 5 i 7

Technik zgłasza awarię. M5 odpowiada za stan techniczny, M1 za nowy przydział, a M3 za informację w terminalu.

![I03 · Niedostępność bramki](diagramy/I03.svg)

[Źródło PlantUML](diagramy/I03.puml)

### I04 · Zgłoszenie zagubionego bagażu

I04   /   Specyfikacja integracji, rozdziały 5 i 7

Sprawa pozostaje w module bagażowym. Powiązanie z rezerwacją określa pasażera, który otrzyma informację.

![I04 · Zgłoszenie zagubionego bagażu](diagramy/I04.svg)

[Źródło PlantUML](diagramy/I04.puml)

<a id="rozdzial-04"></a>

## 04  /  Przypadki użycia

### UC01 · Rejestracja pasażera

UC01   /   Pasażer   ·   WF-001

Adres e-mail identyfikuje konto. Profil podróżnego powstaje razem z kontem i rolą pasażera.

![UC01 · Rejestracja pasażera](diagramy/UC01.svg)

[Źródło PlantUML](diagramy/UC01.puml)

### UC02 · Logowanie i wylogowanie

UC02   /   Pasażer i wszystkie role pracownicze   ·   WF-002, WF-003, WF-035

Role wszystkich dziewięciu grup użytkowników podlegają temu samemu mechanizmowi uwierzytelnienia.

![UC02 · Logowanie i wylogowanie](diagramy/UC02.svg)

[Źródło PlantUML](diagramy/UC02.puml)

### UC03 · Zarządzanie kontami oraz rolami

UC03   /   Administrator systemu   ·   WF-005, WF-035, WF-063

Administrator może utworzyć, odczytać, zmienić lub dezaktywować konto oraz nadać rolę.

![UC03 · Zarządzanie kontami oraz rolami](diagramy/UC03.svg)

[Źródło PlantUML](diagramy/UC03.puml)

### UC04 · Konfiguracja systemu

UC04   /   Administrator systemu   ·   WF-048

Zmiana konfiguracji pozostawia ślad pozwalający ustalić wykonawcę operacji.

![UC04 · Konfiguracja systemu](diagramy/UC04.svg)

[Źródło PlantUML](diagramy/UC04.puml)

### UC05 · Przeglądanie dziennika zdarzeń

UC05   /   Administrator systemu   ·   WF-036, WF-039

Administrator filtruje wpisy według daty, typu i użytkownika. Po wybraniu wpisu widzi jego szczegóły.

![UC05 · Przeglądanie dziennika zdarzeń](diagramy/UC05.svg)

[Źródło PlantUML](diagramy/UC05.puml)

### UC06 · Wyszukiwanie lotów i przeglądanie szczegółów

UC06   /   Pasażer   ·   WF-006, WF-007

Wynik wyszukiwania uwzględnia trasę, dzień wylotu i liczbę podróżnych.

![UC06 · Wyszukiwanie lotów i przeglądanie szczegółów](diagramy/UC06.svg)

[Źródło PlantUML](diagramy/UC06.puml)

### UC07 · Utworzenie rezerwacji

UC07   /   Pasażer   ·   WF-008, WF-011

Jedna rezerwacja grupuje uczestników jednego lotu. PNR identyfikuje rezerwację także przed płatnością.

![UC07 · Utworzenie rezerwacji](diagramy/UC07.svg)

[Źródło PlantUML](diagramy/UC07.puml)

### UC08 · Przeglądanie i anulowanie rezerwacji

UC08   /   Pasażer   ·   WF-010, WF-054

Pasażer ma dostęp do własnej rezerwacji. Anulowanie uruchamia zwolnienie przydziałów i rozliczenie zgodnie z taryfą.

![UC08 · Przeglądanie i anulowanie rezerwacji](diagramy/UC08.svg)

[Źródło PlantUML](diagramy/UC08.puml)

### UC09 · Wybór miejsca

UC09   /   Pasażer   ·   WF-009, WF-011

Miejsce jest przydzielane w obrębie konkretnego lotu. Dwie równoczesne próby rozstrzyga zapis atomowy.

![UC09 · Wybór miejsca](diagramy/UC09.svg)

[Źródło PlantUML](diagramy/UC09.puml)

### UC10 · Obsługa płatności

UC10   /   Pasażer, Zewnętrzny system płatności   ·   WF-012, WF-013, WF-014

Operator płatności jest symulowany. Identyfikator transakcji pozwala rozpoznać powtórne potwierdzenie.

![UC10 · Obsługa płatności](diagramy/UC10.svg)

[Źródło PlantUML](diagramy/UC10.puml)

### UC11 · Odprawa online

UC11   /   Pasażer   ·   WF-015, WF-017, WF-009

Pasażer odprawia wybranych podróżnych. Osobna karta z kodem QR powstaje po udanej odprawie każdego z nich.

![UC11 · Odprawa online](diagramy/UC11.svg)

[Źródło PlantUML](diagramy/UC11.puml)

### UC12 · Pobranie karty pokładowej

UC12   /   Pasażer   ·   WF-017, WF-055

Pasażer otrzymuje PDF karty wystawionej dla ukończonej odprawy.

![UC12 · Pobranie karty pokładowej](diagramy/UC12.svg)

[Źródło PlantUML](diagramy/UC12.puml)

### UC13 · Zamawianie usług dodatkowych i zgłaszanie bagażu

UC13   /   Pasażer   ·   WF-051, WF-052

Usługa i deklaracja bagażowa są niezależnymi rozszerzeniami własnej rezerwacji.

![UC13 · Zamawianie usług dodatkowych i zgłaszanie bagażu](diagramy/UC13.svg)

[Źródło PlantUML](diagramy/UC13.puml)

### UC14 · Wyszukanie rezerwacji

UC14   /   Pracownik odprawy   ·   WF-016, WF-018, WF-054

Pracownik odprawy odnajduje rezerwację po PNR i weryfikuje dane podróżnego przed dalszą obsługą.

![UC14 · Wyszukanie rezerwacji](diagramy/UC14.svg)

[Źródło PlantUML](diagramy/UC14.puml)

### UC15 · Weryfikacja danych pasażera

UC15   /   Pracownik odprawy   ·   WF-018

Pracownik porównuje okazany dokument z danymi uczestnika rezerwacji.

![UC15 · Weryfikacja danych pasażera](diagramy/UC15.svg)

[Źródło PlantUML](diagramy/UC15.puml)

### UC16 · Odprawa stanowiskowa

UC16   /   Pracownik odprawy   ·   WF-016, WF-018, WF-017

Stanowisko korzysta z wyszukania rezerwacji i weryfikacji osoby. Po nadaniu miejsca pracownik wydaje kartę.

![UC16 · Odprawa stanowiskowa](diagramy/UC16.svg)

[Źródło PlantUML](diagramy/UC16.puml)

### UC17 · Rejestracja bagażu i druk etykiety

UC17   /   Pracownik odprawy   ·   WF-027, WF-060

Rejestracja wiąże sztukę bagażu z podróżnym i lotem. Wznowienie wydruku używa tej samej etykiety.

![UC17 · Rejestracja bagażu i druk etykiety](diagramy/UC17.svg)

[Źródło PlantUML](diagramy/UC17.puml)

### UC18 · Weryfikacja wejścia na pokład

UC18   /   Pracownik odprawy   ·   WF-029

Skan karty sprawdza lot i stan boardingu. Pierwsze uprawnione wejście jednocześnie zużywa kartę.

![UC18 · Weryfikacja wejścia na pokład](diagramy/UC18.svg)

[Źródło PlantUML](diagramy/UC18.puml)

### UC19 · Obsługa zagubionego bagażu

UC19   /   Pracownik odprawy   ·   WF-062, WF-028

Pracownik identyfikuje bagaż po etykiecie, odtwarza ostatni ruch i prowadzi sprawę aż do odnalezienia.

![UC19 · Obsługa zagubionego bagażu](diagramy/UC19.svg)

[Źródło PlantUML](diagramy/UC19.puml)

### UC20 · Przeglądanie harmonogramu lotów

UC20   /   Pracownik obsługi naziemnej, Kontroler ruchu lotniczego, Pracownik terminala   ·   WF-023, WF-058

Rozkład obejmuje przyloty i odloty. Zakres szczegółów zależy od roli odbiorcy.

![UC20 · Przeglądanie harmonogramu lotów](diagramy/UC20.svg)

[Źródło PlantUML](diagramy/UC20.puml)

### UC21 · Zarządzanie danymi i statusem lotu

UC21   /   Kontroler ruchu lotniczego   ·   WF-019, WF-020, WF-021, WF-022

Kontroler tworzy lot albo aktualizuje jego dane i status. Rejestr zmian zachowuje autora oraz czas.

![UC21 · Zarządzanie danymi i statusem lotu](diagramy/UC21.svg)

[Źródło PlantUML](diagramy/UC21.puml)

### UC22 · Przydzielanie zasobów lotniczych

UC22   /   Kontroler ruchu lotniczego   ·   WF-022, WF-024, WF-056, WF-057

Przydział pasa, stanowiska lub samolotu wymaga kontroli nakładania się przedziałów czasu.

![UC22 · Przydzielanie zasobów lotniczych](diagramy/UC22.svg)

[Źródło PlantUML](diagramy/UC22.puml)

### UC23 · Wykrywanie konfliktów operacyjnych

UC23   /   Kontroler ruchu lotniczego   ·   WF-024

Dwa przydziały kolidują, gdy obejmują ten sam zasób i nakładające się przedziały.

![UC23 · Wykrywanie konfliktów operacyjnych](diagramy/UC23.svg)

[Źródło PlantUML](diagramy/UC23.puml)

### UC24 · Zarządzanie bramkami i stanowiskami odprawy

UC24   /   Pracownik terminala   ·   WF-025, WF-026

Terminal obsługuje bramki i stanowiska odprawy. Zapis przydziału przechodzi przez właściciela zasobu.

![UC24 · Zarządzanie bramkami i stanowiskami odprawy](diagramy/UC24.svg)

[Źródło PlantUML](diagramy/UC24.puml)

### UC25 · Monitorowanie przepływu pasażerów

UC25   /   Pracownik terminala   ·   WF-061

Liczba odpraw i wejść wraz z obserwacjami stref pomaga pracownikowi zorganizować ruch pasażerów.

![UC25 · Monitorowanie przepływu pasażerów](diagramy/UC25.svg)

[Źródło PlantUML](diagramy/UC25.puml)

### UC26 · Obsługa samolotu po lądowaniu

UC26   /   Pracownik obsługi naziemnej   ·   WF-042

Po przylocie obsługa potwierdza samolot i rejestruje czas rozpoczęcia oraz zakończenia czynności.

![UC26 · Obsługa samolotu po lądowaniu](diagramy/UC26.svg)

[Źródło PlantUML](diagramy/UC26.puml)

### UC27 · Przygotowanie samolotu do kolejnego lotu

UC27   /   Pracownik obsługi naziemnej   ·   WF-041

Gotowość samolotu wynika z ukończenia wymaganych zadań, takich jak tankowanie, catering i załadunek.

![UC27 · Przygotowanie samolotu do kolejnego lotu](diagramy/UC27.svg)

[Źródło PlantUML](diagramy/UC27.puml)

### UC28 · Rejestrowanie załadunku i rozładunku bagażu

UC28   /   Pracownik obsługi naziemnej   ·   WF-028, WF-043

Każdy skan etykiety potwierdza właściwy lot przed zapisaniem załadunku albo rozładunku.

![UC28 · Rejestrowanie załadunku i rozładunku bagażu](diagramy/UC28.svg)

[Źródło PlantUML](diagramy/UC28.puml)

### UC29 · Obsługa zgłoszeń technicznych

UC29   /   Pracownik techniczny   ·   WF-034

Usterka zawiera lokalizację i datę. Technik może wyłączyć urządzenie, a po naprawie zamknąć zgłoszenie.

![UC29 · Obsługa zgłoszeń technicznych](diagramy/UC29.svg)

[Źródło PlantUML](diagramy/UC29.puml)

### UC30 · Przeglądy i ewidencja wyposażenia

UC30   /   Pracownik techniczny   ·   WF-045, WF-046

Ewidencja łączy lokalizację i stan urządzenia z planem oraz wynikami jego przeglądów.

![UC30 · Przeglądy i ewidencja wyposażenia](diagramy/UC30.svg)

[Źródło PlantUML](diagramy/UC30.puml)

### UC31 · Rejestrowanie i obsługa incydentów

UC31   /   Pracownik bezpieczeństwa   ·   WF-037, WF-047

Dyżurny rejestruje kategorię, priorytet i prowadzącego. Działania oraz kolejne statusy tworzą historię sprawy.

![UC31 · Rejestrowanie i obsługa incydentów](diagramy/UC31.svg)

[Źródło PlantUML](diagramy/UC31.puml)

### UC32 · Zarządzanie personelem

UC32   /   Pracownik administracji   ·   WF-030

Administracja łączy konto pracownika z działem, stanowiskiem i grafikiem.

![UC32 · Zarządzanie personelem](diagramy/UC32.svg)

[Źródło PlantUML](diagramy/UC32.puml)

### UC33 · Generowanie i eksport raportów

UC33   /   Pracownik administracji   ·   WF-038

Pracownik wybiera typ zestawienia i przedział dat. Eksport zachowuje te same filtry.

![UC33 · Generowanie i eksport raportów](diagramy/UC33.svg)

[Źródło PlantUML](diagramy/UC33.puml)

### UC34 · Analiza finansów i rozliczeń

UC34   /   Pracownik administracji   ·   WF-049

Zestawienie rozróżnia obciążenia, zwroty i nieudane próby. Przychód jest sumowany według waluty.

![UC34 · Analiza finansów i rozliczeń](diagramy/UC34.svg)

[Źródło PlantUML](diagramy/UC34.puml)

### UC35 · Przekazanie powiadomienia

UC35   /   System lotniska i zewnętrzny system powiadomień   ·   WF-050

Zmiana lotu, anulowanie lub odprawa wyzwala przekazanie komunikatu do zewnętrznego dostawcy.

![UC35 · Przekazanie powiadomienia](diagramy/UC35.svg)

[Źródło PlantUML](diagramy/UC35.puml)

### UC36 · Złożenie reklamacji

UC36   /   Pasażer   ·   WF-053

Pasażer może zgłosić problem z lotem, rezerwacją, bagażem lub usługą lotniska.

![UC36 · Złożenie reklamacji](diagramy/UC36.svg)

[Źródło PlantUML](diagramy/UC36.puml)

### UC37 · Przeglądanie powiadomień

UC37   /   Pasażer   ·   WF-050

Skrzynka udostępnia wyłącznie wiadomości adresata i pamięta moment odczytu.

![UC37 · Przeglądanie powiadomień](diagramy/UC37.svg)

[Źródło PlantUML](diagramy/UC37.puml)

### UC38 · Przeglądanie i realizacja zadań

UC38   /   Pracownik obsługi naziemnej   ·   WF-032, WF-033

Pracownik widzi własne zadania. Zgłoszenie przeszkody pozwala koordynatorowi odróżnić zadanie zablokowane od ukończonego.

![UC38 · Przeglądanie i realizacja zadań](diagramy/UC38.svg)

[Źródło PlantUML](diagramy/UC38.puml)

### UC39 · Przydzielanie zadań pracownikom

UC39   /   Pracownik administracji   ·   WF-031

Przydział wymaga zgodności zmiany, dostępności i kwalifikacji pracownika.

![UC39 · Przydzielanie zadań pracownikom](diagramy/UC39.svg)

[Źródło PlantUML](diagramy/UC39.puml)

### UC40 · Obsługa reklamacji

UC40   /   Pracownik administracji   ·   WF-053

Pracownik administracji wybiera reklamację, zapisuje rozstrzygnięcie i udostępnia odpowiedź pasażerowi.

![UC40 · Obsługa reklamacji](diagramy/UC40.svg)

[Źródło PlantUML](diagramy/UC40.puml)

<a id="rozdzial-05"></a>

## 05  /  Scenariusze uzupełniające

### S01 · Edycja własnego profilu

S01   /   Właściciel konta   ·   WF-004

Właściciel aktualizuje wyłącznie dozwolone pola własnego profilu.

![S01 · Edycja własnego profilu](diagramy/S01.svg)

[Źródło PlantUML](diagramy/S01.puml)

### S02 · Ewidencja linii lotniczych

S02   /   Kontroler ruchu lotniczego   ·   WF-040

Kontroler wyszukuje przewoźnika i aktualizuje jego dane albo rejestruje nową linię.

![S02 · Ewidencja linii lotniczych](diagramy/S02.svg)

[Źródło PlantUML](diagramy/S02.puml)

### S03 · Zatwierdzenie operacji ATC

S03   /   Kontroler ruchu lotniczego   ·   WF-059

Symulacja zapisuje decyzję kontrolera o operacji startu lub lądowania.

![S03 · Zatwierdzenie operacji ATC](diagramy/S03.svg)

[Źródło PlantUML](diagramy/S03.puml)

### S04 · Planowanie sprzątania

S04   /   Pracownik techniczny   ·   WF-044

Technik wskazuje obszar i termin sprzątania. Wykonanie aktualizuje stan zadania.

![S04 · Planowanie sprzątania](diagramy/S04.svg)

[Źródło PlantUML](diagramy/S04.puml)

### S05 · Monitorowanie stanu usług

S05   /   Administrator systemu   ·   WF-039

Panel administratora pokazuje stan usług i błędy. Usterka usługi trafia do dziennika monitoringu.

![S05 · Monitorowanie stanu usług](diagramy/S05.svg)

[Źródło PlantUML](diagramy/S05.puml)

### S06 · Historia zmian lotu

S06   /   Kontroler ruchu lotniczego   ·   WF-021, WF-036

Kontroler odtwarza kolejność zmian danych lotu wraz z czasem i autorem.

![S06 · Historia zmian lotu](diagramy/S06.svg)

[Źródło PlantUML](diagramy/S06.puml)

### S07 · Rozpoczęcie boardingu

S07   /   Pracownik terminala   ·   WF-021, WF-025, WF-029

Pracownik terminala sprawdza bramkę i zgłasza rozpoczęcie boardingu właścicielowi lotu.

![S07 · Rozpoczęcie boardingu](diagramy/S07.svg)

[Źródło PlantUML](diagramy/S07.puml)

### S08 · Rezerwacja parkingu

S08   /   Pasażer   ·   WF-052

Pasażer wybiera usługę parkingową. Miejsce można przydzielić po sprawdzeniu dostępności w podanym okresie.

![S08 · Rezerwacja parkingu](diagramy/S08.svg)

[Źródło PlantUML](diagramy/S08.puml)

### S09 · Kontrola przepustki

S09   /   Pracownik bezpieczeństwa   ·   WF-035, WF-036, WF-047

Kontrola w strefie uwzględnia osobę, zakres przepustki oraz czas jej ważności.

![S09 · Kontrola przepustki](diagramy/S09.svg)

[Źródło PlantUML](diagramy/S09.puml)

### S10 · Odbiór zmian operacyjnych

S10   /   Pracownik lotniska   ·   WF-050

Pracownik otrzymuje zmiany rozkładu, przydziału bramek, zgłoszenia awarii lub incydentu odpowiednio do swojej roli.

![S10 · Odbiór zmian operacyjnych](diagramy/S10.svg)

[Źródło PlantUML](diagramy/S10.puml)

<a id="rozdzial-06"></a>

## 06  /  Powiązania ze źródłami

### Wymagania funkcjonalne SRS

Odszukaj wymaganie według WF. Dwie ostatnie kolumny wskazują identyfikatory diagramów z bieżącej specyfikacji.

| Wymaganie | Przedmiot wymagania | SRS 1.1 (archiwum) | UC / S w SRS 1.2 | PU / HU w SRS 1.2 |
|---|---|---|---|---|
| WF-001 | Rejestracja pasażera | UC1 | UC01 | HU-PAS-01 |
| WF-002 | Logowanie | UC2 | UC02 | HU-PAS-02, HU-ODP-01 |
| WF-003 | Wylogowanie | UC56 | UC02 | — |
| WF-004 | Zarządzanie własnym kontem | UC57 | S01 | — |
| WF-005 | Zarządzanie rolami | UC49 | UC03 | HU-SYS-05, HU-SYS-06 |
| WF-006 | Wyszukiwanie lotów | UC3 | UC06 | HU-PAS-03 |
| WF-007 | Szczegóły lotu | UC3 | UC06 | HU-PAS-04, HU-ODP-09 |
| WF-008 | Tworzenie rezerwacji | PU-01, UC5 | UC07 | PU-01, HU-PAS-05 |
| WF-009 | Wybór miejsca | PU-02, UC11 | UC09, UC11 | PU-02, HU-PAS-07 |
| WF-010 | Anulowanie rezerwacji | UC9 | UC08 | HU-PAS-08 |
| WF-011 | Weryfikacja miejsc | PU-01, UC5 | UC07, UC09 | PU-01, HU-PAS-05, HU-PAS-07 |
| WF-012 | Inicjowanie płatności | PU-01, UC6–UC7 | UC10 | PU-01, HU-PAS-06 |
| WF-013 | Weryfikacja płatności | PU-01, UC7 | UC10 | PU-01, HU-PAS-06 |
| WF-014 | Rejestrowanie transakcji | PU-01, UC6–UC7 | UC10 | PU-01, HU-PAS-06, HU-ADM-05 |

### Wymagania funkcjonalne SRS

Odszukaj wymaganie według WF. Dwie ostatnie kolumny wskazują identyfikatory diagramów z bieżącej specyfikacji.

| Wymaganie | Przedmiot wymagania | SRS 1.1 (archiwum) | UC / S w SRS 1.2 | PU / HU w SRS 1.2 |
|---|---|---|---|---|
| WF-015 | Odprawa online | PU-02, UC10 | UC11 | PU-02, HU-PAS-09 |
| WF-016 | Odprawa stanowiskowa | PU-03, UC27 | UC14, UC16 | PU-03, HU-ODP-02, HU-ODP-04 |
| WF-017 | Generowanie karty pokładowej | PU-02, UC12 | UC11, UC12, UC16 | PU-02, HU-PAS-10, HU-ODP-08 |
| WF-018 | Weryfikacja pasażera | PU-03, UC27 | UC14, UC15, UC16 | PU-03, HU-ODP-03 |
| WF-019 | Dodawanie lotu | UC17–UC18 | UC21 | HU-KON-03 |
| WF-020 | Edycja lotu | UC17–UC18 | UC21 | HU-KON-04 |
| WF-021 | Aktualizacja statusu lotu | PU-04, UC4, UC24–UC25 | UC21, S06, S07 | PU-04, HU-KON-06, HU-KON-10, HU-TER-08 |
| WF-022 | Przypisywanie samolotu | UC19 | UC21, UC22 | HU-KON-05 |
| WF-023 | Harmonogram lotów | UC4, UC17 | UC20 | HU-KON-02, HU-KON-07, HU-NAZ-04 |
| WF-024 | Wykrywanie konfliktów | UC19–UC21 | UC22, UC23 | HU-KON-08, HU-KON-09 |
| WF-025 | Zarządzanie bramkami | UC30–UC31 | UC24, S07 | HU-TER-02, HU-TER-03, HU-TER-04 |
| WF-026 | Zarządzanie stanowiskami odprawy | UC55 | UC24 | HU-TER-05, HU-TER-06 |
| WF-027 | Rejestrowanie bagażu | PU-03, UC28 | UC17 | PU-03, HU-ODP-05 |
| WF-028 | Status bagażu | UC34 | UC19, UC28 | HU-NAZ-06, HU-NAZ-07 |

### Wymagania funkcjonalne SRS

Odszukaj wymaganie według WF. Dwie ostatnie kolumny wskazują identyfikatory diagramów z bieżącej specyfikacji.

| Wymaganie | Przedmiot wymagania | SRS 1.1 (archiwum) | UC / S w SRS 1.2 | PU / HU w SRS 1.2 |
|---|---|---|---|---|
| WF-029 | Wejście na pokład | UC32 | UC18, S07 | — |
| WF-030 | Zarządzanie personelem | UC39 | UC32 | HU-ADM-08 |
| WF-031 | Przydzielanie zadań | UC40 | UC39 | HU-NAZ-02, HU-ADM-09 |
| WF-032 | Aktualizacja statusu zadania | UC40 | UC38 | HU-NAZ-03, HU-NAZ-09 |
| WF-033 | Przeglądanie zadań | UC40 | UC38 | HU-NAZ-02, HU-ADM-09 |
| WF-034 | Rejestrowanie usterek | UC42 | UC29 | HU-TEC-03, HU-TEC-04 |
| WF-035 | Kontrola dostępu | UC49 | UC02, UC03, S09 | HU-SYS-05, HU-SYS-06 |
| WF-036 | Rejestrowanie zdarzeń | UC53 | UC05, S06, S09 | HU-SYS-07, HU-KON-10 |
| WF-037 | Obsługa incydentów | PU-05, UC46–UC47 | UC31 | PU-05, HU-BEZ-03, HU-BEZ-05, HU-BEZ-10 |
| WF-038 | Generowanie raportów | UC52 | UC33 | HU-ADM-03, HU-ADM-10, HU-TEC-10, HU-BEZ-09 |
| WF-039 | Przeglądanie dziennika zdarzeń | UC53 | UC05, S05 | HU-SYS-07, HU-SYS-08, HU-SYS-10 |
| WF-040 | Zarządzanie liniami lotniczymi | UC26 | S02 | — |
| WF-041 | Przygotowanie samolotu do lotu | UC36 | UC27 | HU-NAZ-08, HU-NAZ-10 |
| WF-042 | Obsługa samolotu po lądowaniu | UC37 | UC26 | HU-NAZ-08 |

### Wymagania funkcjonalne SRS

Odszukaj wymaganie według WF. Dwie ostatnie kolumny wskazują identyfikatory diagramów z bieżącej specyfikacji.

| Wymaganie | Przedmiot wymagania | SRS 1.1 (archiwum) | UC / S w SRS 1.2 | PU / HU w SRS 1.2 |
|---|---|---|---|---|
| WF-043 | Załadunek i rozładunek bagażu | UC38 | UC28 | HU-NAZ-06, HU-NAZ-07 |
| WF-044 | Planowanie sprzątania | UC41 | S04 | — |
| WF-045 | Przeprowadzanie przeglądów technicznych | UC43 | UC30 | HU-TEC-06, HU-TEC-07 |
| WF-046 | Zarządzanie wyposażeniem | UC44 | UC30 | HU-TEC-02, HU-TEC-08, HU-TEC-09 |
| WF-047 | Monitorowanie bezpieczeństwa lotniska | PU-05, UC45 | UC31, S09 | PU-05, HU-BEZ-02, HU-BEZ-07 |
| WF-048 | Zarządzanie konfiguracją systemu | UC50 | UC04 | HU-SYS-09 |
| WF-049 | Zarządzanie finansami i rozliczeniami | UC51 | UC34 | HU-ADM-05 |
| WF-050 | Wysyłanie powiadomień | PU-04, UC54 | UC35, UC37, S10 | PU-04, HU-NAZ-05, HU-TER-10, HU-TEC-05, HU-BEZ-08 |
| WF-051 | Zgłaszanie bagażu | UC14 | UC13 | — |
| WF-052 | Zamawianie usług dodatkowych | UC15 | UC13, S08 | — |
| WF-053 | Składanie reklamacji | UC16 | UC36, UC40 | HU-PAS-11, HU-ADM-06, HU-ADM-07 |
| WF-054 | Zarządzanie rezerwacją | UC8 | UC08, UC14 | HU-PAS-08, HU-ODP-02 |
| WF-055 | Pobieranie karty pokładowej | UC13 | UC12 | HU-PAS-10 |
| WF-056 | Przydzielanie pasa startowego | UC20 | UC22 | HU-KON-08, HU-KON-09 |

### Wymagania funkcjonalne SRS

Odszukaj wymaganie według WF. Dwie ostatnie kolumny wskazują identyfikatory diagramów z bieżącej specyfikacji.

| Wymaganie | Przedmiot wymagania | SRS 1.1 (archiwum) | UC / S w SRS 1.2 | PU / HU w SRS 1.2 |
|---|---|---|---|---|
| WF-057 | Przydzielanie stanowiska postojowego | UC21 | UC22 | HU-KON-08, HU-KON-09 |
| WF-058 | Monitorowanie ruchu lotniczego | UC22 | UC20 | HU-KON-02, HU-KON-07 |
| WF-059 | Zatwierdzanie operacji lotniczych | UC23 | S03 | — |
| WF-060 | Drukowanie etykiet bagażowych | UC29 | UC17 | HU-ODP-06 |
| WF-061 | Zarządzanie przepływem pasażerów | UC33 | UC25 | HU-TER-07, HU-TER-09 |
| WF-062 | Obsługa zagubionego bagażu | UC35 | UC19 | HU-ODP-10 |
| WF-063 | Zarządzanie użytkownikami | UC48 | UC03 | HU-SYS-02, HU-SYS-03, HU-SYS-04 |

### Źródła i notacja

Repozytorium SzymekK-lab/Airport-  ·  gałąź main  ·  wersja 2a60ca52cdfd

- [Diagram przypadków użycia i aktorzy](https://github.com/SzymekK-lab/Airport-/blob/2a60ca52cdfd8f3d3e63e8d15519309c32c8551c/ISI_26-27_20_Lotnisko_Szymon_Kaletka/Roboczy/Labolatorium1/diagramu_przypadk%C3%B3w_u%C5%BCycia_UML)
- [Historie użytkowników z Laboratorium 1](https://github.com/SzymekK-lab/Airport-/blob/2a60ca52cdfd8f3d3e63e8d15519309c32c8551c/ISI_26-27_20_Lotnisko_Szymon_Kaletka/Roboczy/Labolatorium1/Laboratorium_1_Specyfikacja_Wymagan_ZSOL_Kaletka_Szymon)
- [Specyfikacja SRS z Laboratorium 2](https://github.com/SzymekK-lab/Airport-/blob/2a60ca52cdfd8f3d3e63e8d15519309c32c8551c/ISI_26-27_20_Lotnisko_Szymon_Kaletka/Roboczy/Labolatorium2/SRS_ISI_26-27_SZOL_Kaletka_Szymon.tex)
- [Wyjściowy model klas z Laboratorium 3](https://github.com/SzymekK-lab/Airport-/blob/2a60ca52cdfd8f3d3e63e8d15519309c32c8551c/ISI_26-27_20_Lotnisko_Szymon_Kaletka/Roboczy/Laboratorium3/UML_diagram_code)
- [Specyfikacja integracji modułów](https://github.com/SzymekK-lab/Airport-/blob/2a60ca52cdfd8f3d3e63e8d15519309c32c8551c/ISI_26-27_20_Lotnisko_Szymon_Kaletka/brudnopis/przep%C5%82yw%20danych%20/dokumnet.md)
- [Wyjściowy model danych ER](https://github.com/SzymekK-lab/Airport-/blob/2a60ca52cdfd8f3d3e63e8d15519309c32c8551c/ISI_26-27_20_Lotnisko_Szymon_Kaletka/Roboczy/Laboratorium3/ER_diagram_code)
- [Pełny model klas UML](https://github.com/SzymekK-lab/Airport-/blob/main/ISI_26-27_20_Lotnisko_Szymon_Kaletka/Roboczy/Laboratorium3/Opracowanie/diagramy/UML-calosc.svg)
- [Pełny model danych ER](https://github.com/SzymekK-lab/Airport-/blob/main/ISI_26-27_20_Lotnisko_Szymon_Kaletka/Roboczy/Laboratorium3/Opracowanie/diagramy/ER-calosc.svg)
- [OMG Unified Modeling Language 2.5.1 · rozdziały 9, 11 i 17](https://www.omg.org/spec/UML/2.5.1/PDF)
- [Michał Wolski · diagram klas](https://wolski.pro/diagramy-uml/diagram-klas/)
- [Michał Wolski · diagram sekwencji](https://wolski.pro/diagramy-uml/diagram-sekwencji/)
- [Lucid · notacja diagramu ER](https://lucid.co/pl/diagramy/diagram-erd/poradnik)

<a id="rozdzial-aneks"></a>

## Aneks  /  Historie użytkowników

### HU-PAS-01 · Założyć konto

HU-PAS-01   /   Pasażer   ·   WF-001   ·   UC01

Jako pasażer chcę założyć konto, aby korzystać z usług systemu.

![HU-PAS-01 · Założyć konto](diagramy/HU-PAS-01.svg)

[Źródło PlantUML](diagramy/HU-PAS-01.puml)

### HU-PAS-02 · Zalogować się do systemu

HU-PAS-02   /   Pasażer   ·   WF-002, WF-003, WF-035   ·   UC02

Jako pasażer chcę zalogować się do systemu, aby uzyskać dostęp do swoich rezerwacji.

![HU-PAS-02 · Zalogować się do systemu](diagramy/HU-PAS-02.svg)

[Źródło PlantUML](diagramy/HU-PAS-02.puml)

### HU-PAS-03 · Wyszukiwać loty według miejsca wylotu, celu podróży i daty

HU-PAS-03   /   Pasażer   ·   WF-006, WF-007   ·   UC06

Jako pasażer chcę wyszukiwać loty według miejsca wylotu, celu podróży i daty, aby znaleźć odpowiednie połączenie.

![HU-PAS-03 · Wyszukiwać loty według miejsca wylotu, celu podróży i daty](diagramy/HU-PAS-03.svg)

[Źródło PlantUML](diagramy/HU-PAS-03.puml)

### HU-PAS-04 · Przeglądać szczegóły lotu

HU-PAS-04   /   Pasażer   ·   WF-006, WF-007   ·   UC06

Jako pasażer chcę przeglądać szczegóły lotu, aby poznać jego trasę, godziny i aktualny status.

![HU-PAS-04 · Przeglądać szczegóły lotu](diagramy/HU-PAS-04.svg)

[Źródło PlantUML](diagramy/HU-PAS-04.puml)

### HU-PAS-05 · Tworzyć rezerwację

HU-PAS-05   /   Pasażer   ·   WF-008, WF-011   ·   UC07

Jako pasażer chcę tworzyć rezerwację, aby zarezerwować miejsce na wybranym locie.

![HU-PAS-05 · Tworzyć rezerwację](diagramy/HU-PAS-05.svg)

[Źródło PlantUML](diagramy/HU-PAS-05.puml)

### HU-PAS-06 · Opłacić rezerwację

HU-PAS-06   /   Pasażer   ·   WF-012, WF-013, WF-014   ·   UC10

Jako pasażer chcę opłacić rezerwację, aby uzyskać jej potwierdzenie.

![HU-PAS-06 · Opłacić rezerwację](diagramy/HU-PAS-06.svg)

[Źródło PlantUML](diagramy/HU-PAS-06.puml)

### HU-PAS-07 · Wybrać dostępne miejsce w samolocie

HU-PAS-07   /   Pasażer   ·   WF-009, WF-011   ·   UC09

Jako pasażer chcę wybrać dostępne miejsce w samolocie, aby podróżować na preferowanym miejscu.

![HU-PAS-07 · Wybrać dostępne miejsce w samolocie](diagramy/HU-PAS-07.svg)

[Źródło PlantUML](diagramy/HU-PAS-07.puml)

### HU-PAS-08 · Przeglądać i zarządzać swoimi rezerwacjami

HU-PAS-08   /   Pasażer   ·   WF-010, WF-054   ·   UC08

Jako pasażer chcę przeglądać i zarządzać swoimi rezerwacjami, aby kontrolować ich status.

![HU-PAS-08 · Przeglądać i zarządzać swoimi rezerwacjami](diagramy/HU-PAS-08.svg)

[Źródło PlantUML](diagramy/HU-PAS-08.puml)

### HU-PAS-09 · Wykonać odprawę online

HU-PAS-09   /   Pasażer   ·   WF-015, WF-017, WF-009   ·   UC11

Jako pasażer chcę wykonać odprawę online, aby ograniczyć czas obsługi na lotnisku.

![HU-PAS-09 · Wykonać odprawę online](diagramy/HU-PAS-09.svg)

[Źródło PlantUML](diagramy/HU-PAS-09.puml)

### HU-PAS-10 · Pobrać kartę pokładową

HU-PAS-10   /   Pasażer   ·   WF-017, WF-055   ·   UC12

Jako pasażer chcę pobrać kartę pokładową, aby przedstawić ją podczas wejścia na pokład.

![HU-PAS-10 · Pobrać kartę pokładową](diagramy/HU-PAS-10.svg)

[Źródło PlantUML](diagramy/HU-PAS-10.puml)

### HU-PAS-11 · Złożyć reklamację dotyczącą usług lotniska lub obsługi rezerwacji

HU-PAS-11   /   Pasażer   ·   WF-053   ·   UC36

Jako pasażer chcę złożyć reklamację dotyczącą usług lotniska lub obsługi rezerwacji, aby zgłosić problem i uzyskać odpowiedź.

![HU-PAS-11 · Złożyć reklamację dotyczącą usług lotniska lub obsługi rezerwacji](diagramy/HU-PAS-11.svg)

[Źródło PlantUML](diagramy/HU-PAS-11.puml)

### HU-ODP-01 · Zalogować się do systemu

HU-ODP-01   /   Pracownik odprawy   ·   WF-002, WF-003, WF-035   ·   UC02

Jako pracownik odprawy chcę zalogować się do systemu, aby korzystać z funkcji stanowiska odprawy.

![HU-ODP-01 · Zalogować się do systemu](diagramy/HU-ODP-01.svg)

[Źródło PlantUML](diagramy/HU-ODP-01.puml)

### HU-ODP-02 · Wyszukiwać rezerwacje pasażerów

HU-ODP-02   /   Pracownik odprawy   ·   WF-016, WF-018, WF-054   ·   UC14

Jako pracownik odprawy chcę wyszukiwać rezerwacje pasażerów, aby szybko odnaleźć ich dane.

![HU-ODP-02 · Wyszukiwać rezerwacje pasażerów](diagramy/HU-ODP-02.svg)

[Źródło PlantUML](diagramy/HU-ODP-02.puml)

### HU-ODP-03 · Weryfikować dane pasażera

HU-ODP-03   /   Pracownik odprawy   ·   WF-018   ·   UC15

Jako pracownik odprawy chcę weryfikować dane pasażera, aby potwierdzić jego uprawnienie do odprawy.

![HU-ODP-03 · Weryfikować dane pasażera](diagramy/HU-ODP-03.svg)

[Źródło PlantUML](diagramy/HU-ODP-03.puml)

### HU-ODP-04 · Wykonywać odprawę stanowiskową

HU-ODP-04   /   Pracownik odprawy   ·   WF-016, WF-018, WF-017   ·   UC16

Jako pracownik odprawy chcę wykonywać odprawę stanowiskową, aby obsługiwać pasażerów, którzy nie odprawili się online.

![HU-ODP-04 · Wykonywać odprawę stanowiskową](diagramy/HU-ODP-04.svg)

[Źródło PlantUML](diagramy/HU-ODP-04.puml)

### HU-ODP-05 · Rejestrować bagaż pasażera

HU-ODP-05   /   Pracownik odprawy   ·   WF-027, WF-060   ·   UC17

Jako pracownik odprawy chcę rejestrować bagaż pasażera, aby przekazać go do dalszej obsługi.

![HU-ODP-05 · Rejestrować bagaż pasażera](diagramy/HU-ODP-05.svg)

[Źródło PlantUML](diagramy/HU-ODP-05.puml)

### HU-ODP-06 · Drukować etykiety bagażowe

HU-ODP-06   /   Pracownik odprawy   ·   WF-027, WF-060   ·   UC17

Jako pracownik odprawy chcę drukować etykiety bagażowe, aby umożliwić identyfikację bagażu.

![HU-ODP-06 · Drukować etykiety bagażowe](diagramy/HU-ODP-06.svg)

[Źródło PlantUML](diagramy/HU-ODP-06.puml)

### HU-ODP-07 · Sprawdzać przydzielone miejsce pasażera

HU-ODP-07   /   Pracownik odprawy   ·   WF-016, WF-018, WF-017   ·   UC16

Jako pracownik odprawy chcę sprawdzać przydzielone miejsce pasażera, aby potwierdzić dane podróży.

![HU-ODP-07 · Sprawdzać przydzielone miejsce pasażera](diagramy/HU-ODP-07.svg)

[Źródło PlantUML](diagramy/HU-ODP-07.puml)

### HU-ODP-08 · Generować kartę pokładową

HU-ODP-08   /   Pracownik odprawy   ·   WF-016, WF-018, WF-017   ·   UC16

Jako pracownik odprawy chcę generować kartę pokładową, aby przekazać ją pasażerowi.

![HU-ODP-08 · Generować kartę pokładową](diagramy/HU-ODP-08.svg)

[Źródło PlantUML](diagramy/HU-ODP-08.puml)

### HU-ODP-09 · Sprawdzać status lotu

HU-ODP-09   /   Pracownik odprawy   ·   WF-023, WF-058   ·   UC20

Jako pracownik odprawy chcę sprawdzać status lotu, aby informować pasażerów o zmianach.

![HU-ODP-09 · Sprawdzać status lotu](diagramy/HU-ODP-09.svg)

[Źródło PlantUML](diagramy/HU-ODP-09.puml)

### HU-ODP-10 · Rejestrować problemy związane z bagażem

HU-ODP-10   /   Pracownik odprawy   ·   WF-062, WF-028   ·   UC19

Jako pracownik odprawy chcę rejestrować problemy związane z bagażem, aby umożliwić ich dalszą obsługę.

![HU-ODP-10 · Rejestrować problemy związane z bagażem](diagramy/HU-ODP-10.svg)

[Źródło PlantUML](diagramy/HU-ODP-10.puml)

### HU-NAZ-01 · Zalogować się do systemu

HU-NAZ-01   /   Pracownik obsługi naziemnej   ·   WF-002, WF-003, WF-035   ·   UC02

Jako pracownik obsługi naziemnej chcę zalogować się do systemu, aby uzyskać dostęp do przydzielonych zadań.

![HU-NAZ-01 · Zalogować się do systemu](diagramy/HU-NAZ-01.svg)

[Źródło PlantUML](diagramy/HU-NAZ-01.puml)

### HU-NAZ-02 · Przeglądać listę przydzielonych zadań

HU-NAZ-02   /   Pracownik obsługi naziemnej   ·   WF-032, WF-033   ·   UC38

Jako pracownik obsługi naziemnej chcę przeglądać listę przydzielonych zadań, aby znać zakres swoich obowiązków.

![HU-NAZ-02 · Przeglądać listę przydzielonych zadań](diagramy/HU-NAZ-02.svg)

[Źródło PlantUML](diagramy/HU-NAZ-02.puml)

### HU-NAZ-03 · Aktualizować status wykonywanego zadania

HU-NAZ-03   /   Pracownik obsługi naziemnej   ·   WF-032, WF-033   ·   UC38

Jako pracownik obsługi naziemnej chcę aktualizować status wykonywanego zadania, aby informować o postępie prac.

![HU-NAZ-03 · Aktualizować status wykonywanego zadania](diagramy/HU-NAZ-03.svg)

[Źródło PlantUML](diagramy/HU-NAZ-03.puml)

### HU-NAZ-04 · Przeglądać harmonogram przylotów i odlotów

HU-NAZ-04   /   Pracownik obsługi naziemnej   ·   WF-023, WF-058   ·   UC20

Jako pracownik obsługi naziemnej chcę przeglądać harmonogram przylotów i odlotów, aby planować czynności operacyjne.

![HU-NAZ-04 · Przeglądać harmonogram przylotów i odlotów](diagramy/HU-NAZ-04.svg)

[Źródło PlantUML](diagramy/HU-NAZ-04.puml)

### HU-NAZ-05 · Otrzymywać informacje o zmianach w harmonogramie

HU-NAZ-05   /   Pracownik obsługi naziemnej   ·   WF-050   ·   S10

Jako pracownik obsługi naziemnej chcę otrzymywać informacje o zmianach w harmonogramie, aby dostosować swoją pracę.

![HU-NAZ-05 · Otrzymywać informacje o zmianach w harmonogramie](diagramy/HU-NAZ-05.svg)

[Źródło PlantUML](diagramy/HU-NAZ-05.puml)

### HU-NAZ-06 · Rejestrować załadunek bagażu

HU-NAZ-06   /   Pracownik obsługi naziemnej   ·   WF-028, WF-043   ·   UC28

Jako pracownik obsługi naziemnej chcę rejestrować załadunek bagażu, aby potwierdzić jego umieszczenie w samolocie.

![HU-NAZ-06 · Rejestrować załadunek bagażu](diagramy/HU-NAZ-06.svg)

[Źródło PlantUML](diagramy/HU-NAZ-06.puml)

### HU-NAZ-07 · Rejestrować rozładunek bagażu

HU-NAZ-07   /   Pracownik obsługi naziemnej   ·   WF-028, WF-043   ·   UC28

Jako pracownik obsługi naziemnej chcę rejestrować rozładunek bagażu, aby aktualizować jego status.

![HU-NAZ-07 · Rejestrować rozładunek bagażu](diagramy/HU-NAZ-07.svg)

[Źródło PlantUML](diagramy/HU-NAZ-07.puml)

### HU-NAZ-08 · Sprawdzać informacje o samolocie

HU-NAZ-08   /   Pracownik obsługi naziemnej   ·   WF-042   ·   UC26

Jako pracownik obsługi naziemnej chcę sprawdzać informacje o samolocie, aby przygotować go do obsługi.

![HU-NAZ-08 · Sprawdzać informacje o samolocie](diagramy/HU-NAZ-08.svg)

[Źródło PlantUML](diagramy/HU-NAZ-08.puml)

### HU-NAZ-09 · Zgłaszać problemy podczas realizacji zadań

HU-NAZ-09   /   Pracownik obsługi naziemnej   ·   WF-032, WF-033   ·   UC38

Jako pracownik obsługi naziemnej chcę zgłaszać problemy podczas realizacji zadań, aby umożliwić ich rozwiązanie.

![HU-NAZ-09 · Zgłaszać problemy podczas realizacji zadań](diagramy/HU-NAZ-09.svg)

[Źródło PlantUML](diagramy/HU-NAZ-09.puml)

### HU-NAZ-10 · Potwierdzać zakończenie obsługi samolotu

HU-NAZ-10   /   Pracownik obsługi naziemnej   ·   WF-041   ·   UC27

Jako pracownik obsługi naziemnej chcę potwierdzać zakończenie obsługi samolotu, aby poinformować inne działy o gotowości operacyjnej.

![HU-NAZ-10 · Potwierdzać zakończenie obsługi samolotu](diagramy/HU-NAZ-10.svg)

[Źródło PlantUML](diagramy/HU-NAZ-10.puml)

### HU-KON-01 · Zalogować się do systemu

HU-KON-01   /   Kontroler ruchu lotniczego   ·   WF-002, WF-003, WF-035   ·   UC02

Jako kontroler ruchu lotniczego chcę zalogować się do systemu, aby uzyskać dostęp do informacji operacyjnych.

![HU-KON-01 · Zalogować się do systemu](diagramy/HU-KON-01.svg)

[Źródło PlantUML](diagramy/HU-KON-01.puml)

### HU-KON-02 · Przeglądać harmonogram lotów

HU-KON-02   /   Kontroler ruchu lotniczego   ·   WF-023, WF-058   ·   UC20

Jako kontroler ruchu lotniczego chcę przeglądać harmonogram lotów, aby monitorować zaplanowane operacje.

![HU-KON-02 · Przeglądać harmonogram lotów](diagramy/HU-KON-02.svg)

[Źródło PlantUML](diagramy/HU-KON-02.puml)

### HU-KON-03 · Dodawać nowe loty

HU-KON-03   /   Kontroler ruchu lotniczego   ·   WF-019, WF-020, WF-021, WF-022   ·   UC21

Jako kontroler ruchu lotniczego chcę dodawać nowe loty, aby aktualizować plan operacyjny lotniska.

![HU-KON-03 · Dodawać nowe loty](diagramy/HU-KON-03.svg)

[Źródło PlantUML](diagramy/HU-KON-03.puml)

### HU-KON-04 · Edytować informacje o lotach

HU-KON-04   /   Kontroler ruchu lotniczego   ·   WF-019, WF-020, WF-021, WF-022   ·   UC21

Jako kontroler ruchu lotniczego chcę edytować informacje o lotach, aby uwzględniać zmiany w rozkładzie.

![HU-KON-04 · Edytować informacje o lotach](diagramy/HU-KON-04.svg)

[Źródło PlantUML](diagramy/HU-KON-04.puml)

### HU-KON-05 · Przypisywać samoloty do lotów

HU-KON-05   /   Kontroler ruchu lotniczego   ·   WF-022, WF-024, WF-056, WF-057   ·   UC22

Jako kontroler ruchu lotniczego chcę przypisywać samoloty do lotów, aby zapewnić prawidłowe wykorzystanie floty.

![HU-KON-05 · Przypisywać samoloty do lotów](diagramy/HU-KON-05.svg)

[Źródło PlantUML](diagramy/HU-KON-05.puml)

### HU-KON-06 · Aktualizować status lotu

HU-KON-06   /   Kontroler ruchu lotniczego   ·   WF-019, WF-020, WF-021, WF-022   ·   UC21

Jako kontroler ruchu lotniczego chcę aktualizować status lotu, aby inne działy miały dostęp do aktualnych informacji.

![HU-KON-06 · Aktualizować status lotu](diagramy/HU-KON-06.svg)

[Źródło PlantUML](diagramy/HU-KON-06.puml)

### HU-KON-07 · Sprawdzać opóźnienia lotów

HU-KON-07   /   Kontroler ruchu lotniczego   ·   WF-023, WF-058   ·   UC20

Jako kontroler ruchu lotniczego chcę sprawdzać opóźnienia lotów, aby reagować na zmiany operacyjne.

![HU-KON-07 · Sprawdzać opóźnienia lotów](diagramy/HU-KON-07.svg)

[Źródło PlantUML](diagramy/HU-KON-07.puml)

### HU-KON-08 · Sprawdzać dostępność zasobów lotniska

HU-KON-08   /   Kontroler ruchu lotniczego   ·   WF-024   ·   UC23

Jako kontroler ruchu lotniczego chcę sprawdzać dostępność zasobów lotniska, aby unikać konfliktów w harmonogramie.

![HU-KON-08 · Sprawdzać dostępność zasobów lotniska](diagramy/HU-KON-08.svg)

[Źródło PlantUML](diagramy/HU-KON-08.puml)

### HU-KON-09 · Otrzymywać informacje o konfliktach przypisania zasobów

HU-KON-09   /   Kontroler ruchu lotniczego   ·   WF-024   ·   UC23

Jako kontroler ruchu lotniczego chcę otrzymywać informacje o konfliktach przypisania zasobów, aby móc je rozwiązać.

![HU-KON-09 · Otrzymywać informacje o konfliktach przypisania zasobów](diagramy/HU-KON-09.svg)

[Źródło PlantUML](diagramy/HU-KON-09.puml)

### HU-KON-10 · Przeglądać historię zmian lotów

HU-KON-10   /   Kontroler ruchu lotniczego   ·   WF-021, WF-036   ·   S06

Jako kontroler ruchu lotniczego chcę przeglądać historię zmian lotów, aby analizować przebieg operacji.

![HU-KON-10 · Przeglądać historię zmian lotów](diagramy/HU-KON-10.svg)

[Źródło PlantUML](diagramy/HU-KON-10.puml)

### HU-TER-01 · Zalogować się do systemu

HU-TER-01   /   Pracownik terminala   ·   WF-002, WF-003, WF-035   ·   UC02

Jako pracownik terminala chcę zalogować się do systemu, aby korzystać z modułu zarządzania terminalem.

![HU-TER-01 · Zalogować się do systemu](diagramy/HU-TER-01.svg)

[Źródło PlantUML](diagramy/HU-TER-01.puml)

### HU-TER-02 · Przeglądać dostępne bramki

HU-TER-02   /   Pracownik terminala   ·   WF-025, WF-026   ·   UC24

Jako pracownik terminala chcę przeglądać dostępne bramki, aby sprawdzić ich aktualny status.

![HU-TER-02 · Przeglądać dostępne bramki](diagramy/HU-TER-02.svg)

[Źródło PlantUML](diagramy/HU-TER-02.puml)

### HU-TER-03 · Przypisywać bramki do lotów

HU-TER-03   /   Pracownik terminala   ·   WF-025, WF-026   ·   UC24

Jako pracownik terminala chcę przypisywać bramki do lotów, aby organizować wejście pasażerów na pokład.

![HU-TER-03 · Przypisywać bramki do lotów](diagramy/HU-TER-03.svg)

[Źródło PlantUML](diagramy/HU-TER-03.puml)

### HU-TER-04 · Zmieniać status bramek

HU-TER-04   /   Pracownik terminala   ·   WF-025, WF-026   ·   UC24

Jako pracownik terminala chcę zmieniać status bramek, aby informować o ich dostępności.

![HU-TER-04 · Zmieniać status bramek](diagramy/HU-TER-04.svg)

[Źródło PlantUML](diagramy/HU-TER-04.puml)

### HU-TER-05 · Zarządzać stanowiskami odprawy

HU-TER-05   /   Pracownik terminala   ·   WF-025, WF-026   ·   UC24

Jako pracownik terminala chcę zarządzać stanowiskami odprawy, aby zapewnić ich właściwe wykorzystanie.

![HU-TER-05 · Zarządzać stanowiskami odprawy](diagramy/HU-TER-05.svg)

[Źródło PlantUML](diagramy/HU-TER-05.puml)

### HU-TER-06 · Przypisywać stanowiska odprawy do lotów

HU-TER-06   /   Pracownik terminala   ·   WF-025, WF-026   ·   UC24

Jako pracownik terminala chcę przypisywać stanowiska odprawy do lotów, aby usprawnić obsługę pasażerów.

![HU-TER-06 · Przypisywać stanowiska odprawy do lotów](diagramy/HU-TER-06.svg)

[Źródło PlantUML](diagramy/HU-TER-06.puml)

### HU-TER-07 · Monitorować przepływ pasażerów

HU-TER-07   /   Pracownik terminala   ·   WF-061   ·   UC25

Jako pracownik terminala chcę monitorować przepływ pasażerów, aby zapobiegać przeciążeniu obszarów terminala.

![HU-TER-07 · Monitorować przepływ pasażerów](diagramy/HU-TER-07.svg)

[Źródło PlantUML](diagramy/HU-TER-07.puml)

### HU-TER-08 · Aktualizować informacje o rozpoczęciu boardingu

HU-TER-08   /   Pracownik terminala   ·   WF-021, WF-025, WF-029   ·   S07

Jako pracownik terminala chcę aktualizować informacje o rozpoczęciu boardingu, aby udostępniać aktualne informacje.

![HU-TER-08 · Aktualizować informacje o rozpoczęciu boardingu](diagramy/HU-TER-08.svg)

[Źródło PlantUML](diagramy/HU-TER-08.puml)

### HU-TER-09 · Monitorować wykorzystanie zasobów terminala

HU-TER-09   /   Pracownik terminala   ·   WF-025, WF-026   ·   UC24

Jako pracownik terminala chcę monitorować wykorzystanie zasobów terminala, aby wykrywać problemy organizacyjne.

![HU-TER-09 · Monitorować wykorzystanie zasobów terminala](diagramy/HU-TER-09.svg)

[Źródło PlantUML](diagramy/HU-TER-09.puml)

### HU-TER-10 · Otrzymywać powiadomienia o zmianach przydziału bramek

HU-TER-10   /   Pracownik terminala   ·   WF-050   ·   S10

Jako pracownik terminala chcę otrzymywać powiadomienia o zmianach przydziału bramek, aby odpowiednio reagować.

![HU-TER-10 · Otrzymywać powiadomienia o zmianach przydziału bramek](diagramy/HU-TER-10.svg)

[Źródło PlantUML](diagramy/HU-TER-10.puml)

### HU-TEC-01 · Zalogować się do systemu

HU-TEC-01   /   Pracownik techniczny   ·   WF-002, WF-003, WF-035   ·   UC02

Jako pracownik techniczny chcę zalogować się do systemu, aby uzyskać dostęp do informacji technicznych.

![HU-TEC-01 · Zalogować się do systemu](diagramy/HU-TEC-01.svg)

[Źródło PlantUML](diagramy/HU-TEC-01.puml)

### HU-TEC-02 · Przeglądać listę urządzeń i zasobów

HU-TEC-02   /   Pracownik techniczny   ·   WF-045, WF-046   ·   UC30

Jako pracownik techniczny chcę przeglądać listę urządzeń i zasobów, aby monitorować ich stan.

![HU-TEC-02 · Przeglądać listę urządzeń i zasobów](diagramy/HU-TEC-02.svg)

[Źródło PlantUML](diagramy/HU-TEC-02.puml)

### HU-TEC-03 · Rejestrować usterki

HU-TEC-03   /   Pracownik techniczny   ·   WF-034   ·   UC29

Jako pracownik techniczny chcę rejestrować usterki, aby dokumentować problemy techniczne.

![HU-TEC-03 · Rejestrować usterki](diagramy/HU-TEC-03.svg)

[Źródło PlantUML](diagramy/HU-TEC-03.puml)

### HU-TEC-04 · Aktualizować status usterek

HU-TEC-04   /   Pracownik techniczny   ·   WF-034   ·   UC29

Jako pracownik techniczny chcę aktualizować status usterek, aby informować o postępie napraw.

![HU-TEC-04 · Aktualizować status usterek](diagramy/HU-TEC-04.svg)

[Źródło PlantUML](diagramy/HU-TEC-04.puml)

### HU-TEC-05 · Otrzymywać zgłoszenia awarii

HU-TEC-05   /   Pracownik techniczny   ·   WF-050   ·   S10

Jako pracownik techniczny chcę otrzymywać zgłoszenia awarii, aby szybko podejmować działania.

![HU-TEC-05 · Otrzymywać zgłoszenia awarii](diagramy/HU-TEC-05.svg)

[Źródło PlantUML](diagramy/HU-TEC-05.puml)

### HU-TEC-06 · Planować przeglądy techniczne

HU-TEC-06   /   Pracownik techniczny   ·   WF-045, WF-046   ·   UC30

Jako pracownik techniczny chcę planować przeglądy techniczne, aby utrzymywać urządzenia w odpowiednim stanie.

![HU-TEC-06 · Planować przeglądy techniczne](diagramy/HU-TEC-06.svg)

[Źródło PlantUML](diagramy/HU-TEC-06.puml)

### HU-TEC-07 · Rejestrować wykonane przeglądy

HU-TEC-07   /   Pracownik techniczny   ·   WF-045, WF-046   ·   UC30

Jako pracownik techniczny chcę rejestrować wykonane przeglądy, aby zachować historię konserwacji.

![HU-TEC-07 · Rejestrować wykonane przeglądy](diagramy/HU-TEC-07.svg)

[Źródło PlantUML](diagramy/HU-TEC-07.puml)

### HU-TEC-08 · Zarządzać informacjami o wyposażeniu

HU-TEC-08   /   Pracownik techniczny   ·   WF-045, WF-046   ·   UC30

Jako pracownik techniczny chcę zarządzać informacjami o wyposażeniu, aby kontrolować stan zasobów.

![HU-TEC-08 · Zarządzać informacjami o wyposażeniu](diagramy/HU-TEC-08.svg)

[Źródło PlantUML](diagramy/HU-TEC-08.puml)

### HU-TEC-09 · Oznaczać urządzenia jako niedostępne

HU-TEC-09   /   Pracownik techniczny   ·   WF-034   ·   UC29

Jako pracownik techniczny chcę oznaczać urządzenia jako niedostępne, aby zapobiegać ich wykorzystaniu podczas awarii.

![HU-TEC-09 · Oznaczać urządzenia jako niedostępne](diagramy/HU-TEC-09.svg)

[Źródło PlantUML](diagramy/HU-TEC-09.puml)

### HU-TEC-10 · Generować zestawienia usterek

HU-TEC-10   /   Pracownik techniczny   ·   WF-038   ·   UC33

Jako pracownik techniczny chcę generować zestawienia usterek, aby analizować powtarzające się problemy.

![HU-TEC-10 · Generować zestawienia usterek](diagramy/HU-TEC-10.svg)

[Źródło PlantUML](diagramy/HU-TEC-10.puml)

### HU-BEZ-01 · Zalogować się do systemu

HU-BEZ-01   /   Pracownik bezpieczeństwa   ·   WF-002, WF-003, WF-035   ·   UC02

Jako pracownik bezpieczeństwa chcę zalogować się do systemu, aby uzyskać dostęp do modułu bezpieczeństwa.

![HU-BEZ-01 · Zalogować się do systemu](diagramy/HU-BEZ-01.svg)

[Źródło PlantUML](diagramy/HU-BEZ-01.puml)

### HU-BEZ-02 · Przeglądać rejestrowane zdarzenia

HU-BEZ-02   /   Pracownik bezpieczeństwa   ·   WF-037, WF-047   ·   UC31

Jako pracownik bezpieczeństwa chcę przeglądać rejestrowane zdarzenia, aby monitorować sytuację na lotnisku.

![HU-BEZ-02 · Przeglądać rejestrowane zdarzenia](diagramy/HU-BEZ-02.svg)

[Źródło PlantUML](diagramy/HU-BEZ-02.puml)

### HU-BEZ-03 · Rejestrować incydenty

HU-BEZ-03   /   Pracownik bezpieczeństwa   ·   WF-037, WF-047   ·   UC31

Jako pracownik bezpieczeństwa chcę rejestrować incydenty, aby dokumentować niebezpieczne sytuacje.

![HU-BEZ-03 · Rejestrować incydenty](diagramy/HU-BEZ-03.svg)

[Źródło PlantUML](diagramy/HU-BEZ-03.puml)

### HU-BEZ-04 · Przypisywać kategorię do incydentu

HU-BEZ-04   /   Pracownik bezpieczeństwa   ·   WF-037, WF-047   ·   UC31

Jako pracownik bezpieczeństwa chcę przypisywać kategorię do incydentu, aby określić jego rodzaj i ważność.

![HU-BEZ-04 · Przypisywać kategorię do incydentu](diagramy/HU-BEZ-04.svg)

[Źródło PlantUML](diagramy/HU-BEZ-04.puml)

### HU-BEZ-05 · Aktualizować status incydentu

HU-BEZ-05   /   Pracownik bezpieczeństwa   ·   WF-037, WF-047   ·   UC31

Jako pracownik bezpieczeństwa chcę aktualizować status incydentu, aby informować o przebiegu jego obsługi.

![HU-BEZ-05 · Aktualizować status incydentu](diagramy/HU-BEZ-05.svg)

[Źródło PlantUML](diagramy/HU-BEZ-05.puml)

### HU-BEZ-06 · Przypisywać incydenty do odpowiednich pracowników

HU-BEZ-06   /   Pracownik bezpieczeństwa   ·   WF-037, WF-047   ·   UC31

Jako pracownik bezpieczeństwa chcę przypisywać incydenty do odpowiednich pracowników, aby zapewnić ich obsługę.

![HU-BEZ-06 · Przypisywać incydenty do odpowiednich pracowników](diagramy/HU-BEZ-06.svg)

[Źródło PlantUML](diagramy/HU-BEZ-06.puml)

### HU-BEZ-07 · Przeglądać historię incydentów

HU-BEZ-07   /   Pracownik bezpieczeństwa   ·   WF-037, WF-047   ·   UC31

Jako pracownik bezpieczeństwa chcę przeglądać historię incydentów, aby analizować wcześniejsze zdarzenia.

![HU-BEZ-07 · Przeglądać historię incydentów](diagramy/HU-BEZ-07.svg)

[Źródło PlantUML](diagramy/HU-BEZ-07.puml)

### HU-BEZ-08 · Otrzymywać powiadomienia o nowych incydentach

HU-BEZ-08   /   Pracownik bezpieczeństwa   ·   WF-050   ·   S10

Jako pracownik bezpieczeństwa chcę otrzymywać powiadomienia o nowych incydentach, aby szybko reagować.

![HU-BEZ-08 · Otrzymywać powiadomienia o nowych incydentach](diagramy/HU-BEZ-08.svg)

[Źródło PlantUML](diagramy/HU-BEZ-08.puml)

### HU-BEZ-09 · Generować raporty dotyczące incydentów

HU-BEZ-09   /   Pracownik bezpieczeństwa   ·   WF-038   ·   UC33

Jako pracownik bezpieczeństwa chcę generować raporty dotyczące incydentów, aby analizować poziom bezpieczeństwa.

![HU-BEZ-09 · Generować raporty dotyczące incydentów](diagramy/HU-BEZ-09.svg)

[Źródło PlantUML](diagramy/HU-BEZ-09.puml)

### HU-BEZ-10 · Dokumentować działania podjęte w związku z incydentem

HU-BEZ-10   /   Pracownik bezpieczeństwa   ·   WF-037, WF-047   ·   UC31

Jako pracownik bezpieczeństwa chcę dokumentować działania podjęte w związku z incydentem, aby zachować historię jego obsługi.

![HU-BEZ-10 · Dokumentować działania podjęte w związku z incydentem](diagramy/HU-BEZ-10.svg)

[Źródło PlantUML](diagramy/HU-BEZ-10.puml)

### HU-ADM-01 · Zalogować się do systemu

HU-ADM-01   /   Pracownik administracji   ·   WF-002, WF-003, WF-035   ·   UC02

Jako pracownik administracji chcę zalogować się do systemu, aby korzystać z funkcji administracyjnych.

![HU-ADM-01 · Zalogować się do systemu](diagramy/HU-ADM-01.svg)

[Źródło PlantUML](diagramy/HU-ADM-01.puml)

### HU-ADM-02 · Przeglądać dane operacyjne lotniska

HU-ADM-02   /   Pracownik administracji   ·   WF-038   ·   UC33

Jako pracownik administracji chcę przeglądać dane operacyjne lotniska, aby kontrolować przebieg jego funkcjonowania.

![HU-ADM-02 · Przeglądać dane operacyjne lotniska](diagramy/HU-ADM-02.svg)

[Źródło PlantUML](diagramy/HU-ADM-02.puml)

### HU-ADM-03 · Generować raporty dotyczące lotów

HU-ADM-03   /   Pracownik administracji   ·   WF-038   ·   UC33

Jako pracownik administracji chcę generować raporty dotyczące lotów, aby analizować działalność lotniska.

![HU-ADM-03 · Generować raporty dotyczące lotów](diagramy/HU-ADM-03.svg)

[Źródło PlantUML](diagramy/HU-ADM-03.puml)

### HU-ADM-04 · Przeglądać zestawienia rezerwacji

HU-ADM-04   /   Pracownik administracji   ·   WF-038   ·   UC33

Jako pracownik administracji chcę przeglądać zestawienia rezerwacji, aby monitorować zainteresowanie połączeniami.

![HU-ADM-04 · Przeglądać zestawienia rezerwacji](diagramy/HU-ADM-04.svg)

[Źródło PlantUML](diagramy/HU-ADM-04.puml)

### HU-ADM-05 · Analizować informacje o płatnościach

HU-ADM-05   /   Pracownik administracji   ·   WF-049   ·   UC34

Jako pracownik administracji chcę analizować informacje o płatnościach, aby kontrolować rozliczenia.

![HU-ADM-05 · Analizować informacje o płatnościach](diagramy/HU-ADM-05.svg)

[Źródło PlantUML](diagramy/HU-ADM-05.puml)

### HU-ADM-06 · Przeglądać reklamacje pasażerów

HU-ADM-06   /   Pracownik administracji   ·   WF-053   ·   UC40

Jako pracownik administracji chcę przeglądać reklamacje pasażerów, aby kontrolować proces ich obsługi.

![HU-ADM-06 · Przeglądać reklamacje pasażerów](diagramy/HU-ADM-06.svg)

[Źródło PlantUML](diagramy/HU-ADM-06.puml)

### HU-ADM-07 · Aktualizować status reklamacji

HU-ADM-07   /   Pracownik administracji   ·   WF-053   ·   UC40

Jako pracownik administracji chcę aktualizować status reklamacji, aby informować o postępie jej rozpatrywania.

![HU-ADM-07 · Aktualizować status reklamacji](diagramy/HU-ADM-07.svg)

[Źródło PlantUML](diagramy/HU-ADM-07.puml)

### HU-ADM-08 · Zarządzać danymi personelu

HU-ADM-08   /   Pracownik administracji   ·   WF-030   ·   UC32

Jako pracownik administracji chcę zarządzać danymi personelu, aby utrzymywać aktualną ewidencję pracowników.

![HU-ADM-08 · Zarządzać danymi personelu](diagramy/HU-ADM-08.svg)

[Źródło PlantUML](diagramy/HU-ADM-08.puml)

### HU-ADM-09 · Przeglądać zestawienia zadań pracowników

HU-ADM-09   /   Pracownik administracji   ·   WF-031   ·   UC39

Jako pracownik administracji chcę przeglądać zestawienia zadań pracowników, aby kontrolować ich realizację.

![HU-ADM-09 · Przeglądać zestawienia zadań pracowników](diagramy/HU-ADM-09.svg)

[Źródło PlantUML](diagramy/HU-ADM-09.puml)

### HU-ADM-10 · Eksportować raporty

HU-ADM-10   /   Pracownik administracji   ·   WF-038   ·   UC33

Jako pracownik administracji chcę eksportować raporty, aby wykorzystywać dane poza systemem.

![HU-ADM-10 · Eksportować raporty](diagramy/HU-ADM-10.svg)

[Źródło PlantUML](diagramy/HU-ADM-10.puml)

### HU-SYS-01 · Zalogować się do panelu administracyjnego

HU-SYS-01   /   Administrator systemu   ·   WF-002, WF-003, WF-035   ·   UC02

Jako administrator systemu chcę zalogować się do panelu administracyjnego, aby zarządzać systemem.

![HU-SYS-01 · Zalogować się do panelu administracyjnego](diagramy/HU-SYS-01.svg)

[Źródło PlantUML](diagramy/HU-SYS-01.puml)

### HU-SYS-02 · Tworzyć konta użytkowników

HU-SYS-02   /   Administrator systemu   ·   WF-005, WF-035, WF-063   ·   UC03

Jako administrator systemu chcę tworzyć konta użytkowników, aby umożliwiać im korzystanie z systemu.

![HU-SYS-02 · Tworzyć konta użytkowników](diagramy/HU-SYS-02.svg)

[Źródło PlantUML](diagramy/HU-SYS-02.puml)

### HU-SYS-03 · Edytować dane użytkowników

HU-SYS-03   /   Administrator systemu   ·   WF-005, WF-035, WF-063   ·   UC03

Jako administrator systemu chcę edytować dane użytkowników, aby utrzymywać aktualność informacji.

![HU-SYS-03 · Edytować dane użytkowników](diagramy/HU-SYS-03.svg)

[Źródło PlantUML](diagramy/HU-SYS-03.puml)

### HU-SYS-04 · Dezaktywować konta

HU-SYS-04   /   Administrator systemu   ·   WF-005, WF-035, WF-063   ·   UC03

Jako administrator systemu chcę dezaktywować konta, aby blokować dostęp osobom nieuprawnionym.

![HU-SYS-04 · Dezaktywować konta](diagramy/HU-SYS-04.svg)

[Źródło PlantUML](diagramy/HU-SYS-04.puml)

### HU-SYS-05 · Przypisywać role użytkownikom

HU-SYS-05   /   Administrator systemu   ·   WF-005, WF-035, WF-063   ·   UC03

Jako administrator systemu chcę przypisywać role użytkownikom, aby określać zakres ich uprawnień.

![HU-SYS-05 · Przypisywać role użytkownikom](diagramy/HU-SYS-05.svg)

[Źródło PlantUML](diagramy/HU-SYS-05.puml)

### HU-SYS-06 · Modyfikować uprawnienia

HU-SYS-06   /   Administrator systemu   ·   WF-005, WF-035, WF-063   ·   UC03

Jako administrator systemu chcę modyfikować uprawnienia, aby dostosowywać dostęp do funkcji systemu.

![HU-SYS-06 · Modyfikować uprawnienia](diagramy/HU-SYS-06.svg)

[Źródło PlantUML](diagramy/HU-SYS-06.puml)

### HU-SYS-07 · Przeglądać dzienniki zdarzeń

HU-SYS-07   /   Administrator systemu   ·   WF-036, WF-039   ·   UC05

Jako administrator systemu chcę przeglądać dzienniki zdarzeń, aby kontrolować aktywność użytkowników.

![HU-SYS-07 · Przeglądać dzienniki zdarzeń](diagramy/HU-SYS-07.svg)

[Źródło PlantUML](diagramy/HU-SYS-07.puml)

### HU-SYS-08 · Monitorować błędy systemowe

HU-SYS-08   /   Administrator systemu   ·   WF-036, WF-039   ·   UC05

Jako administrator systemu chcę monitorować błędy systemowe, aby identyfikować problemy techniczne.

![HU-SYS-08 · Monitorować błędy systemowe](diagramy/HU-SYS-08.svg)

[Źródło PlantUML](diagramy/HU-SYS-08.puml)

### HU-SYS-09 · Konfigurować parametry systemu

HU-SYS-09   /   Administrator systemu   ·   WF-048   ·   UC04

Jako administrator systemu chcę konfigurować parametry systemu, aby dostosowywać jego działanie.

![HU-SYS-09 · Konfigurować parametry systemu](diagramy/HU-SYS-09.svg)

[Źródło PlantUML](diagramy/HU-SYS-09.puml)

### HU-SYS-10 · Monitorować stan usług systemowych

HU-SYS-10   /   Administrator systemu   ·   WF-039   ·   S05

Jako administrator systemu chcę monitorować stan usług systemowych, aby wykrywać problemy z ich dostępnością.

![HU-SYS-10 · Monitorować stan usług systemowych](diagramy/HU-SYS-10.svg)

[Źródło PlantUML](diagramy/HU-SYS-10.puml)
