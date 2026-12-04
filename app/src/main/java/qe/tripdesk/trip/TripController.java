package qe.tripdesk.trip;

import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import qe.tripdesk.api.TripResponse;
import qe.tripdesk.booking.TripNotFoundException;

@RestController
public class TripController {

  private final TripRepository trips;

  public TripController(TripRepository trips) {
    this.trips = trips;
  }

  @GetMapping("/api/trips")
  public List<TripResponse> search(
      @RequestParam String origin,
      @RequestParam String destination,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
  ) {
    return trips.search(origin, destination, date);
  }

  @GetMapping("/api/trips/{id}")
  public TripResponse find(@PathVariable long id) {
    return trips.findById(id).orElseThrow(TripNotFoundException::new);
  }
}
