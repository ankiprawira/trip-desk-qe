package qe.tripdesk.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record BookingRequest(
    @NotNull Long tripId,
    @NotBlank String title,
    @NotBlank String passengerName,
    @NotBlank String nationality,
    @NotBlank String idType,
    @NotBlank String idNumber,
    @NotNull LocalDate birthDate,
    @NotBlank @Email String email,
    @NotBlank String phone,
    @NotBlank String paymentMethod
) {}
