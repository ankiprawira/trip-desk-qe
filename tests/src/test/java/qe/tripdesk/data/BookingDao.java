package qe.tripdesk.data;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

public class BookingDao {

    private final JdbcTemplate jdbcTemplate;

    public BookingDao() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setUrl("jdbc:postgresql://localhost:5433/tripdesk");
        dataSource.setUsername("tripdesk");
        dataSource.setPassword("tripdesk");
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    public Booking findByEmail(String email) {
        return jdbcTemplate.query("""
        SELECT b.passenger_name, b.payment_method, b.payment_status, t.flight_number
        FROM bookings b
        JOIN trips t ON t.id = b.trip_id
        WHERE b.email = ?
        ORDER BY b.id DESC
        LIMIT 1
        """,
        rs -> rs.next()
            ? new Booking(
                rs.getString("passenger_name"),
                rs.getString("flight_number"),
                rs.getString("payment_method"),
                rs.getString("payment_status"))
            : null,
        email);
    }
}
