package pl.zsol.shared.demo;

import java.util.UUID;

/** Identyfikatory z db/demo/V8__dane_demonstracyjne.sql. Używaj ich w testach i zaślepkach. */
public final class DemoIds {

    public static final UUID ACCOUNT_ADMIN = id(1, 1);
    public static final UUID ACCOUNT_PASSENGER = id(1, 2);
    public static final UUID ACCOUNT_CHECKIN = id(1, 3);
    public static final UUID ACCOUNT_GROUND = id(1, 4);
    public static final UUID ACCOUNT_ATC = id(1, 5);
    public static final UUID ACCOUNT_TERMINAL = id(1, 6);
    public static final UUID ACCOUNT_TECHNICIAN = id(1, 7);
    public static final UUID ACCOUNT_SECURITY = id(1, 8);
    public static final UUID ACCOUNT_ADMINISTRATION = id(1, 9);
    public static final UUID ACCOUNT_DIRECTOR = id(1, 10);
    public static final UUID ACCOUNT_PASSENGER_2 = id(1, 11);

    public static final UUID AIRPORT_KRK = id(2, 1);
    public static final UUID AIRPORT_WAW = id(2, 2);
    public static final UUID AIRPORT_LHR = id(2, 3);
    public static final UUID AIRLINE = id(3, 1);
    public static final UUID AIRCRAFT_1 = id(4, 1);
    public static final UUID AIRCRAFT_2 = id(4, 2);
    /** KRK-WAW, SCHEDULED, odlot jutro. */
    public static final UUID FLIGHT_1 = id(5, 1);
    /** KRK-LHR, SCHEDULED, odlot za 7 dni. */
    public static final UUID FLIGHT_2 = id(5, 2);
    public static final UUID TERMINAL = id(6, 1);
    public static final UUID GATE_A1 = id(7, 1);
    public static final UUID GATE_A2 = id(7, 2);
    public static final UUID RUNWAY = id(7, 3);
    public static final UUID CHECKIN_DESK = id(7, 4);
    public static final UUID PARKING_STAND = id(7, 5);

    public static final UUID DEPARTMENT = id(8, 1);
    public static final UUID EMPLOYEE_CHECKIN = id(9, 3);
    public static final UUID EMPLOYEE_GROUND = id(9, 4);
    public static final UUID EMPLOYEE_ATC = id(9, 5);
    public static final UUID EMPLOYEE_TERMINAL = id(9, 6);
    public static final UUID EMPLOYEE_TECHNICIAN = id(9, 7);
    public static final UUID EMPLOYEE_SECURITY = id(9, 8);
    public static final UUID EQUIPMENT_TUG = id(10, 1);

    /** Anna Nowak, konto ACCOUNT_PASSENGER. */
    public static final UUID PASSENGER_1 = id(11, 1);
    /** Jan Nowak, współpasażer bez konta. */
    public static final UUID PASSENGER_2 = id(11, 2);
    /** PNR DEMO01, lot FLIGHT_1, CONFIRMED, dwie osoby. */
    public static final UUID RESERVATION = id(12, 1);
    /** Anna Nowak: odprawiona, miejsce 1A. */
    public static final UUID PARTICIPANT_1 = id(13, 1);
    /** Jan Nowak: jeszcze bez odprawy. */
    public static final UUID PARTICIPANT_2 = id(13, 2);

    public static final UUID SEAT_1A = id(14, 1);
    public static final UUID CHECK_IN = id(16, 1);
    public static final UUID BAGGAGE = id(18, 1);

    private DemoIds() {
    }

    private static UUID id(int group, int number) {
        return UUID.fromString("00000000-0000-0000-%04d-%012d".formatted(group, number));
    }
}
