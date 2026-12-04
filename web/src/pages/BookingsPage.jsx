import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { formatDate, formatMoney, formatTime, listBookings } from "../api";

export default function BookingsPage() {
  const [bookings, setBookings] = useState([]);
  const [error, setError] = useState("");
  const [loaded, setLoaded] = useState(false);

  useEffect(() => {
    listBookings()
      .then(setBookings)
      .catch(() => setError("Could not load bookings"))
      .finally(() => setLoaded(true));
  }, []);

  return (
    <section className="stack">
      <div className="title-row">
        <Link className="back-arrow" to="/" aria-label="Back to search">‹</Link>
        <h1>My bookings</h1>
      </div>
      {error && <p className="error">{error}</p>}
      {!error && loaded && bookings.length === 0 && <p>No paid bookings yet.</p>}
      <ul className="flights">
        {bookings.map((booking) => (
          <li key={booking.id} className="flight">
            <div className="airline">
              <span className="mark">{booking.airline?.slice(0, 1) || "T"}</span>
              <div>
                <strong>{booking.title} {booking.passengerName}</strong>
                <p>{booking.airline} {booking.flightNumber}</p>
                <p>{booking.idType} {booking.idNumber}</p>
              </div>
            </div>
            <div>
              <strong>{formatTime(booking.departsAt, booking.originCode)} {booking.originCode}</strong>
              <p>{formatDate(booking.departsAt, booking.originCode)}</p>
              <p>to {booking.destinationCode}</p>
            </div>
            <div className="fare">
              <strong>{formatMoney(booking.amountCents)}</strong>
              <p>{booking.paymentMethod}</p>
              <span className="status">{booking.paymentStatus}</span>
            </div>
          </li>
        ))}
      </ul>
    </section>
  );
}
