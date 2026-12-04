import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { createBooking, formatMoney, getTrip, loadPassenger } from "../api";

const METHODS = [
  { id: "VIRTUAL_ACCOUNT", label: "Virtual account", detail: "BCA, Mandiri, or BRI" },
  { id: "WALLET", label: "E-wallet", detail: "Pay from a linked balance" },
  { id: "CARD", label: "Credit or debit card", detail: "Visa or Mastercard" }
];

export default function PaymentPage() {
  const { tripId } = useParams();
  const navigate = useNavigate();
  const passenger = loadPassenger();
  const [trip, setTrip] = useState(null);
  const [method, setMethod] = useState("VIRTUAL_ACCOUNT");
  const [cardNumber, setCardNumber] = useState("");
  const [expiryMonth, setExpiryMonth] = useState("");
  const [expiryYear, setExpiryYear] = useState("");
  const [error, setError] = useState("");
  const [booking, setBooking] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (!passenger || String(passenger.tripId) !== String(tripId)) {
      setError("Fill passenger identity first");
      return;
    }
    getTrip(tripId).then(setTrip).catch((caught) => setError(caught.message));
  }, [tripId]);

  async function onPay(event) {
    event.preventDefault();
    if (!passenger) {
      return;
    }
    const month = Number(expiryMonth);
    const year = Number(expiryYear);
    if (method === "CARD" && (cardNumber.replace(/\s/g, "").length < 12 || month < 1 || month > 12 || expiryYear.length !== 2 || !Number.isInteger(year))) {
      setError("Enter the card number and expiry to continue");
      return;
    }
    setSubmitting(true);
    setError("");
    try {
      const created = await createBooking({
        tripId: Number(tripId),
        title: passenger.title,
        passengerName: passenger.passengerName,
        nationality: passenger.nationality,
        idType: passenger.idType,
        idNumber: passenger.idNumber,
        birthDate: passenger.birthDate,
        email: passenger.email,
        phone: passenger.phone,
        paymentMethod: method
      });
      setBooking(created);
    } catch (caught) {
      setError(caught.message);
    } finally {
      setSubmitting(false);
    }
  }

  if (booking) {
    return (
      <section className="panel">
        <p className="eyebrow">Paid</p>
        <h1>Booking {booking.id} confirmed</h1>
        <p>{booking.title} {booking.passengerName} is on {booking.airline} {booking.flightNumber}, {booking.originCode} to {booking.destinationCode}.</p>
        <p>{formatMoney(booking.amountCents)} · {booking.paymentMethod} · {booking.paymentStatus}</p>
        <button type="button" onClick={() => navigate("/bookings")}>View my bookings</button>
      </section>
    );
  }

  return (
    <section className="split">
      <form className="panel stack" onSubmit={onPay}>
        <Link className="back-arrow" to={`/book/${tripId}`} aria-label="Back to passenger">‹</Link>
        <p className="eyebrow">Step 3 of 3</p>
        <h1>Payment</h1>
        {passenger && <p className="lede">Paying for {passenger.title} {passenger.passengerName}</p>}
        <div className="methods">
          {METHODS.map((item) => (
            <label key={item.id} className={method === item.id ? "method selected" : "method"}>
              <input
                type="radio"
                name="paymentMethod"
                value={item.id}
                checked={method === item.id}
                onChange={() => setMethod(item.id)}
              />
              <span>
                <strong>{item.label}</strong>
                <p>{item.detail}</p>
              </span>
            </label>
          ))}
        </div>
        {method === "CARD" && (
          <>
            <label>
              Card number
              <input inputMode="numeric" autoComplete="off" value={cardNumber} onChange={(event) => setCardNumber(event.target.value)} placeholder="Only checked in the browser" />
            </label>
            <div className="grid-2">
              <label>
                Expiry month
                <input inputMode="numeric" autoComplete="off" value={expiryMonth} onChange={(event) => setExpiryMonth(event.target.value)} placeholder="MM" aria-label="Expiry month" />
              </label>
              <label>
                Expiry year
                <input inputMode="numeric" autoComplete="off" value={expiryYear} onChange={(event) => setExpiryYear(event.target.value)} placeholder="YY" aria-label="Expiry year" />
              </label>
            </div>
          </>
        )}
        {error && <p className="error" role="alert">{error}</p>}
        <button type="submit" disabled={submitting || !trip}>{submitting ? "Paying…" : `Pay ${trip ? formatMoney(trip.priceCents) : ""}`}</button>
      </form>
      {trip && (
        <aside className="panel summary">
          <p className="eyebrow">Fare</p>
          <h2>{trip.origin} → {trip.destination}</h2>
          <p>{trip.airline} {trip.flightNumber}</p>
          <p className="price">{formatMoney(trip.priceCents)}</p>
        </aside>
      )}
    </section>
  );
}
