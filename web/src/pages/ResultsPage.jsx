import { useEffect, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { durationLabel, formatMoney, formatTime, searchTrips } from "../api";

const SORTS = [
  { id: "price", label: "Price" },
  { id: "departure", label: "Departure" },
  { id: "duration", label: "Duration" }
];

function durationMinutes(trip) {
  return new Date(trip.arrivesAt) - new Date(trip.departsAt);
}

export default function ResultsPage() {
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const origin = params.get("origin") || "";
  const destination = params.get("destination") || "";
  const date = params.get("date") || "";
  const [trips, setTrips] = useState([]);
  const [sort, setSort] = useState("price");
  const [ascending, setAscending] = useState(true);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let active = true;
    setLoading(true);
    searchTrips(origin, destination, date)
      .then((rows) => {
        if (active) setTrips(rows);
      })
      .catch(() => {
        if (active) setError("Could not load flights");
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [origin, destination, date]);

  const sortLabel = SORTS.find((item) => item.id === sort).label;
  const directionLabel = ascending ? "ascending" : "descending";
  const visible = [...trips].sort((left, right) => {
    let difference = 0;
    if (sort === "departure") {
      difference = new Date(left.departsAt) - new Date(right.departsAt);
    } else if (sort === "duration") {
      difference = durationMinutes(left) - durationMinutes(right);
    } else {
      difference = left.priceCents - right.priceCents || new Date(left.departsAt) - new Date(right.departsAt);
    }
    return ascending ? difference : -difference;
  });

  function cycleSort() {
    if (ascending) {
      setAscending(false);
      return;
    }
    const index = SORTS.findIndex((item) => item.id === sort);
    setSort(SORTS[(index + 1) % SORTS.length].id);
    setAscending(true);
  }

  return (
    <section>
      <div className="results-head">
        <div>
          <p className="eyebrow">Select a flight</p>
          <h1>{origin} to {destination}</h1>
          <p className="lede">{date} · one way</p>
        </div>
        <button type="button" className="ghost sort-button" data-testid="sort-flights" aria-label={`Sort by ${sortLabel}, ${directionLabel}`} onClick={cycleSort}>
          Sort: {sortLabel}
          <span className="sort-icon" aria-hidden="true">{ascending ? "↑" : "↓"}</span>
        </button>
      </div>
      {error && <p className="error">{error}</p>}
      {loading && (
        <div className="loading-overlay" role="status" aria-live="polite">
          <div className="loading-card">
            <p>Looking up airlines…</p>
          </div>
        </div>
      )}
      {!loading && !error && trips.length === 0 && <p>No flights on this date. Try Jakarta to Bali today.</p>}
      <ul className="flights">
        {visible.map((trip) => (
          <li key={trip.id} className="flight">
            <div className="airline">
              <span className="mark">{trip.airline.slice(0, 1)}</span>
              <div>
                <strong>{trip.airline}</strong>
                <p>{trip.flightNumber} · {trip.seatsLeft} seats</p>
              </div>
            </div>
            <div className="leg">
              <div>
                <strong>{formatTime(trip.departsAt, trip.originCode)}</strong>
                <p>{trip.originCode}</p>
              </div>
              <div className="path">
                <span>{durationLabel(trip.departsAt, trip.arrivesAt)}</span>
                <i />
                <span>Direct</span>
              </div>
              <div>
                <strong>{formatTime(trip.arrivesAt, trip.destinationCode)}</strong>
                <p>{trip.destinationCode}</p>
              </div>
            </div>
            <div className="fare">
              <div>
                <strong>{formatMoney(trip.priceCents)}</strong>
                <p>/ passenger</p>
              </div>
              <button
                type="button"
                className="select-flight"
                onClick={() => navigate(`/book/${trip.id}?${params.toString()}`)}
              >
                Select
              </button>
            </div>
          </li>
        ))}
      </ul>
    </section>
  );
}
