package qe.tripdesk.api;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record BookingResponse(
    long id,
    long tripId,
    String airline,
    String flightNumber,
    String origin,
    String originCode,
    String destination,
    String destinationCode,
    OffsetDateTime departsAt,
    OffsetDateTime arrivesAt,
    String title,
    String passengerName,
    String nationality,
    String idType,
    String idNumber,
    LocalDate birthDate,
    String email,
    String phone,
    int amountCents,
    String paymentMethod,
    String paymentStatus,
    OffsetDateTime createdAt
) {}
