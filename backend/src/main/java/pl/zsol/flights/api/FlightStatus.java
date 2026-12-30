package pl.zsol.flights.api;

/** Status lotu. Zapisuje go wyłącznie M1. */
public enum FlightStatus {
    SCHEDULED, DELAYED, BOARDING, BOARDING_COMPLETED, DEPARTED, ARRIVED, CANCELLED
}
