package qe.tripdesk.booking;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import qe.tripdesk.api.BookingRequest;
import qe.tripdesk.api.BookingResponse;
import qe.tripdesk.api.TripResponse;
import qe.tripdesk.trip.TripRepository;

@Repository
public class BookingRepository {

  private static final Set<String> METHODS = Set.of("CARD", "VIRTUAL_ACCOUNT", "WALLET");

  private static final String SELECT = """
      SELECT b.id, b.trip_id, t.airline, t.flight_number, t.origin, t.origin_code,
             t.destination, t.destination_code, t.departs_at, t.arrives_at,
             b.title, b.passenger_name, b.nationality, b.id_type, b.id_number, b.birth_date,
             b.email, b.phone, b.amount_cents, b.payment_method, b.payment_status, b.created_at
      FROM bookings b
      JOIN trips t ON t.id = b.trip_id
      """;

  private static final RowMapper<BookingResponse> ROW = (rs, rowNum) -> new BookingResponse(
      rs.getLong("id"),
      rs.getLong("trip_id"),
      rs.getString("airline"),
      rs.getString("flight_number"),
      rs.getString("origin"),
      rs.getString("origin_code"),
      rs.getString("destination"),
      rs.getString("destination_code"),
      rs.getObject("departs_at", OffsetDateTime.class),
      rs.getObject("arrives_at", OffsetDateTime.class),
      rs.getString("title"),
      rs.getString("passenger_name"),
      rs.getString("nationality"),
      rs.getString("id_type"),
      rs.getString("id_number"),
      rs.getObject("birth_date", LocalDate.class),
      rs.getString("email"),
      rs.getString("phone"),
      rs.getInt("amount_cents"),
      rs.getString("payment_method"),
      rs.getString("payment_status"),
      rs.getObject("created_at", OffsetDateTime.class)
  );

  private final JdbcTemplate jdbc;
  private final TripRepository trips;

  public BookingRepository(JdbcTemplate jdbc, TripRepository trips) {
    this.jdbc = jdbc;
    this.trips = trips;
  }

  @Transactional
  public BookingResponse create(BookingRequest request) {
    if (!METHODS.contains(request.paymentMethod())) {
      throw new IllegalArgumentException("Choose a payment method");
    }
    TripResponse trip = trips.findById(request.tripId()).orElseThrow(TripNotFoundException::new);
    int taken = jdbc.update(
        "UPDATE trips SET seats_left = seats_left - 1 WHERE id = ? AND seats_left > 0",
        trip.id()
    );
    if (taken == 0) {
      throw new NoSeatsLeftException();
    }

    GeneratedKeyHolder keys = new GeneratedKeyHolder();
    jdbc.update(connection -> {
      PreparedStatement statement = connection.prepareStatement(
          """
          INSERT INTO bookings (
            trip_id, title, passenger_name, nationality, id_type, id_number, birth_date,
            email, phone, amount_cents, payment_method, payment_status
          ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'PAID')
          """,
          new String[]{"id"}
      );
      statement.setLong(1, trip.id());
      statement.setString(2, request.title().trim());
      statement.setString(3, request.passengerName().trim());
      statement.setString(4, request.nationality().trim());
      statement.setString(5, request.idType().trim());
      statement.setString(6, request.idNumber().trim());
      statement.setDate(7, Date.valueOf(request.birthDate()));
      statement.setString(8, request.email().trim());
      statement.setString(9, request.phone().trim());
      statement.setInt(10, trip.priceCents());
      statement.setString(11, request.paymentMethod());
      return statement;
    }, keys);

    Number id = keys.getKey();
    if (id == null) {
      throw new IllegalStateException("Booking id was not generated");
    }
    return findById(id.longValue());
  }

  public List<BookingResponse> findAll() {
    return jdbc.query(SELECT + " ORDER BY b.created_at DESC, b.id DESC", ROW);
  }

  private BookingResponse findById(long id) {
    return jdbc.queryForObject(SELECT + " WHERE b.id = ?", ROW, id);
  }
}
