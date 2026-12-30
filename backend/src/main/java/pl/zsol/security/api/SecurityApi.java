package pl.zsol.security.api;

import java.time.Instant;

/** Kontrakt M6. Właściciel: Karol Wójcik. */
public interface SecurityApi {

    SecurityStats stats(Instant from, Instant to);
}
