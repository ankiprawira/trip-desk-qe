package qe.tripdesk.api;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import qe.tripdesk.booking.NoSeatsLeftException;
import qe.tripdesk.booking.TripNotFoundException;

@RestControllerAdvice
public class ApiExceptionHandler {

  @ExceptionHandler(MethodArgumentNotValidException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public Map<String, String> invalid(MethodArgumentNotValidException exception) {
    String message = exception.getBindingResult().getFieldErrors().stream()
        .findFirst()
        .map(error -> error.getField() + " " + error.getDefaultMessage())
        .orElse("Request is invalid");
    return Map.of("message", message);
  }

  @ExceptionHandler(TripNotFoundException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public Map<String, String> missingTrip() {
    return Map.of("message", "Trip was not found");
  }

  @ExceptionHandler(NoSeatsLeftException.class)
  @ResponseStatus(HttpStatus.CONFLICT)
  public Map<String, String> noSeats() {
    return Map.of("message", "No seats left on this trip");
  }

  @ExceptionHandler(IllegalArgumentException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public Map<String, String> badRequest(IllegalArgumentException exception) {
    return Map.of("message", exception.getMessage());
  }
}
