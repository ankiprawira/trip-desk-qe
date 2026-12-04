package qe.tripdesk.trip;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import qe.tripdesk.api.TripResponse;

@Repository
public class TripRepository {

  private static final RowMapper<TripResponse> ROW = (rs, rowNum) -> new TripResponse(
      rs.getLong("id"),
      rs.getString("airline"),
      rs.getString("flight_number"),
      rs.getString("origin"),
      rs.getString("origin_code"),
      rs.getString("destination"),
      rs.getString("destination_code"),
      rs.getObject("departs_at", OffsetDateTime.class),
      rs.getObject("arrives_at", OffsetDateTime.class),
      rs.getInt("price_cents"),
      rs.getInt("seats_left")
  );

  private final JdbcTemplate jdbc;

  public TripRepository(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  public List<TripResponse> search(String origin, String destination, LocalDate date) {
    return jdbc.query(
        """
        SELECT id, airline, flight_number, origin, origin_code, destination, destination_code,
               departs_at, arrives_at, price_cents, seats_left
        FROM trips
        WHERE (lower(origin) = lower(?) OR lower(origin_code) = lower(?))
          AND (lower(destination) = lower(?) OR lower(destination_code) = lower(?))
          AND (departs_at AT TIME ZONE 'Asia/Jakarta')::date = ?
        ORDER BY price_cents, departs_at
        """,
        ROW,
        origin.trim(),
        origin.trim(),
        destination.trim(),
        destination.trim(),
        date
    );
  }

  public Optional<TripResponse> findById(long id) {
    List<TripResponse> rows = jdbc.query(
        """
        SELECT id, airline, flight_number, origin, origin_code, destination, destination_code,
               departs_at, arrives_at, price_cents, seats_left
        FROM trips
        WHERE id = ?
        """,
        ROW,
        id
    );
    return rows.stream().findFirst();
  }
}
