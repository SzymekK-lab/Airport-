package pl.zsol.reservations.api;

import java.math.BigDecimal;

/** @param revenue suma płatności COMPLETED w PLN */
public record ReservationStats(long reservations, long passengers, BigDecimal revenue) {
}
