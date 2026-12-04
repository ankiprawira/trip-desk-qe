package qe.tripdesk.booking;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import qe.tripdesk.api.BookingRequest;
import qe.tripdesk.api.BookingResponse;

@RestController
public class BookingController {

  private final BookingRepository bookings;

  public BookingController(BookingRepository bookings) {
    this.bookings = bookings;
  }

  @PostMapping("/api/bookings")
  public BookingResponse create(@Valid @RequestBody BookingRequest request) {
    return bookings.create(request);
  }

  @GetMapping("/api/bookings")
  public List<BookingResponse> list() {
    return bookings.findAll();
  }
}
