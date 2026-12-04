import { useEffect, useState } from "react";
import { Link, useNavigate, useParams, useSearchParams } from "react-router-dom";
import { formatMoney, formatTime, getTrip, savePassenger } from "../api";
import DepartCalendar from "./DepartCalendar";

const EMPTY = {
  title: "Ms",
  passengerName: "",
  nationality: "Indonesia",
  idType: "KTP",
  idNumber: "",
  birthDate: "",
  email: "",
  phone: ""
};

export default function BookPage() {
  const { tripId } = useParams();
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const [trip, setTrip] = useState(null);
  const [form, setForm] = useState(EMPTY);
  const [error, setError] = useState("");

  useEffect(() => {
    getTrip(tripId).then(setTrip).catch((caught) => setError(caught.message));
  }, [tripId]);

  function setField(name, value) {
    setForm((current) => ({ ...current, [name]: value }));
  }

  function onSubmit(event) {
    event.preventDefault();
    if (!form.passengerName.trim() || !form.idNumber.trim() || !form.phone.trim() || !form.email.trim() || !form.birthDate) {
      setError("Fill the passenger identity before payment");
      return;
    }
    savePassenger({ ...form, tripId: Number(tripId) });
    navigate(`/pay/${tripId}?${params.toString()}`);
  }

  return (
    <section className="split">
      <form className="panel stack" onSubmit={onSubmit}>
        <Link className="back-arrow" to={`/results?${params.toString()}`} aria-label="Back to flights">‹</Link>
        <p className="eyebrow">Step 2 of 3</p>
        <h1>Passenger identity</h1>
        <div className="grid-2">
          <label>
            Title
            <select value={form.title} onChange={(event) => setField("title", event.target.value)}>
              <option>Mr</option>
              <option>Ms</option>
              <option>Mrs</option>
            </select>
          </label>
          <label>
            <span className="field-label">Full name <span className="req" aria-hidden="true">*</span></span>
            <input name="passengerName" required value={form.passengerName} onChange={(event) => setField("passengerName", event.target.value)} />
          </label>
        </div>
        <div className="grid-2">
          <label>
            Nationality
            <input value={form.nationality} onChange={(event) => setField("nationality", event.target.value)} />
          </label>
          <label>
            <span className="field-label">Date of birth <span className="req" aria-hidden="true">*</span></span>
            <DepartCalendar
              value={form.birthDate}
              onChange={(birthDate) => setField("birthDate", birthDate)}
              label="Date of birth"
              confirmLabel="Confirm date of birth"
              testId="birth-date"
              emptyLabel="Select date of birth"
              pickYear
              embeddedLabel={false}
            />
          </label>
        </div>
        <div className="grid-2">
          <label>
            ID type
            <select value={form.idType} onChange={(event) => setField("idType", event.target.value)}>
              <option>KTP</option>
              <option>Passport</option>
            </select>
          </label>
          <label>
            <span className="field-label">ID number <span className="req" aria-hidden="true">*</span></span>
            <input name="idNumber" required value={form.idNumber} onChange={(event) => setField("idNumber", event.target.value)} />
          </label>
        </div>
        <label>
          <span className="field-label">Email <span className="req" aria-hidden="true">*</span></span>
          <input type="email" name="email" required value={form.email} onChange={(event) => setField("email", event.target.value)} />
        </label>
        <label>
          <span className="field-label">Mobile <span className="req" aria-hidden="true">*</span></span>
          <input name="phone" required value={form.phone} onChange={(event) => setField("phone", event.target.value)} placeholder="08…" />
        </label>
        {error && <p className="error" role="alert">{error}</p>}
        <button type="submit">Continue to payment</button>
      </form>
      {trip && (
        <aside className="panel summary">
          <p className="eyebrow">{trip.airline}</p>
          <h2>{trip.flightNumber}</h2>
          <p>{formatTime(trip.departsAt, trip.originCode)} {trip.originCode} → {formatTime(trip.arrivesAt, trip.destinationCode)} {trip.destinationCode}</p>
          <p className="price">{formatMoney(trip.priceCents)}</p>
        </aside>
      )}
    </section>
  );
}
