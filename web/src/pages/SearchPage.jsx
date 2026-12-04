import { useState } from "react";
import { useNavigate } from "react-router-dom";
import CityPicker from "./CityPicker";
import DepartCalendar from "./DepartCalendar";

function todayIso() {
  const now = new Date();
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, "0")}-${String(now.getDate()).padStart(2, "0")}`;
}

function addDays(iso, days) {
  const [year, month, day] = iso.split("-").map(Number);
  const date = new Date(year, month - 1, day + days);
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, "0")}-${String(date.getDate()).padStart(2, "0")}`;
}

export default function SearchPage() {
  const navigate = useNavigate();
  const [origin, setOrigin] = useState("Jakarta");
  const [destination, setDestination] = useState("Bali");
  const [date, setDate] = useState(todayIso);
  const [error, setError] = useState("");

  function onSubmit(event) {
    event.preventDefault();
    if (origin === destination) {
      setError("Choose a different destination");
      return;
    }
    const params = new URLSearchParams({ origin, destination, date });
    navigate(`/results?${params}`);
  }

  const today = todayIso();
  const later = addDays(today, 5);
  const hints = [
    { origin: "Jakarta", destination: "Bali", date: today, label: "Jakarta → Bali, today" },
    { origin: "Jakarta", destination: "Surabaya", date: today, label: "Jakarta → Surabaya, today" },
    { origin: "Bandung", destination: "Yogyakarta", date: later, label: "Bandung → Yogyakarta, in 5 days" }
  ];

  return (
    <section className="hero">
      <p className="eyebrow">Flights</p>
      <h1>Search a flight</h1>
      <p className="lede">One-way fares between Indonesian cities. Pick a date, compare airlines, then fill passenger details and pay.</p>
      <form className="search-bar" onSubmit={onSubmit}>
        <div className="depart-slot">
          <span>From</span>
          <CityPicker value={origin} onChange={setOrigin} label="From" testId="origin" confirmLabel="Confirm origin" exclude={destination} />
        </div>
        <div className="depart-slot">
          <span>To</span>
          <CityPicker value={destination} onChange={setDestination} label="To" testId="destination" confirmLabel="Confirm destination" exclude={origin} />
        </div>
        <div className="depart-slot">
          <span>Depart</span>
          <DepartCalendar value={date} onChange={setDate} embeddedLabel={false} />
        </div>
        <button type="submit">Search</button>
      </form>
      {error && <p className="error" role="alert">{error}</p>}
      <div className="hints">
        {hints.map((hint) => {
          const selected = origin === hint.origin && destination === hint.destination && date === hint.date;
          return (
            <button
              key={hint.label}
              type="button"
              className={selected ? "" : "ghost"}
              onClick={() => { setOrigin(hint.origin); setDestination(hint.destination); setDate(hint.date); }}
            >
              {hint.label}
            </button>
          );
        })}
      </div>
    </section>
  );
}
