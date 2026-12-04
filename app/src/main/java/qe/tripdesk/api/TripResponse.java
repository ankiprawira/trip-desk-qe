package qe.tripdesk.api;

import java.time.OffsetDateTime;

public record TripResponse(
    long id,
    String airline,
    String flightNumber,
    String origin,
    String originCode,
    String destination,
    String destinationCode,
    OffsetDateTime departsAt,
    OffsetDateTime arrivesAt,
    int priceCents,
    int seatsLeft
) {}
