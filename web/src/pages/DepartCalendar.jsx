import { useEffect, useMemo, useRef, useState } from "react";

const WEEKDAYS = ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"];

function parseIso(iso) {
  const [year, month, day] = iso.split("-").map(Number);
  return { year, month, day };
}

function toIso(year, month, day) {
  return `${year}-${String(month).padStart(2, "0")}-${String(day).padStart(2, "0")}`;
}

function todayIso() {
  const now = new Date();
  return toIso(now.getFullYear(), now.getMonth() + 1, now.getDate());
}

function formatDepart(iso, withYear) {
  const { year, month, day } = parseIso(iso);
  return new Intl.DateTimeFormat("en-GB", {
    weekday: "short",
    day: "numeric",
    month: "short",
    year: withYear ? "numeric" : undefined,
    timeZone: "UTC"
  }).format(new Date(Date.UTC(year, month - 1, day)));
}

function monthLabel(year, month) {
  return new Intl.DateTimeFormat("en-GB", {
    month: "long",
    year: "numeric",
    timeZone: "UTC"
  }).format(new Date(Date.UTC(year, month - 1, 1)));
}

function splitDate(iso) {
  const { year, month, day } = parseIso(iso);
  return { day: String(day), month: String(month), year: String(year) };
}

function allowed(iso, pickYear) {
  const today = todayIso();
  if (pickYear) {
    return iso <= today;
  }
  return iso >= today;
}

function dateFromTyped(typed) {
  const day = Number(typed.day);
  const month = Number(typed.month);
  const year = Number(typed.year);
  if (!Number.isInteger(day) || !Number.isInteger(month) || !Number.isInteger(year)) {
    return "";
  }
  if (year < 1920 || month < 1 || month > 12 || day < 1) {
    return "";
  }
  const maxDay = new Date(Date.UTC(year, month, 0)).getUTCDate();
  if (day > maxDay) {
    return "";
  }
  return toIso(year, month, day);
}

function buildCells(year, month) {
  const first = new Date(Date.UTC(year, month - 1, 1));
  const lead = (first.getUTCDay() + 6) % 7;
  const days = new Date(Date.UTC(year, month, 0)).getUTCDate();
  const cells = Array.from({ length: lead }, () => null);
  for (let day = 1; day <= days; day += 1) {
    cells.push(toIso(year, month, day));
  }
  while (cells.length % 7 !== 0) {
    cells.push(null);
  }
  return cells;
}

export default function DepartCalendar({
  value,
  onChange,
  label = "Depart",
  confirmLabel = "Confirm departure date",
  testId = "depart-date",
  emptyLabel = "Select a date",
  initial = todayIso(),
  pickYear = false,
  embeddedLabel = true
}) {
  const field = useRef(null);
  const seed = value || initial;
  const selected = parseIso(seed);
  const [open, setOpen] = useState(false);
  const [cursor, setCursor] = useState({ year: selected.year, month: selected.month });
  const [draft, setDraft] = useState(value || "");
  const [typed, setTyped] = useState(value ? splitDate(value) : { day: "", month: "", year: "" });
  const [dateError, setDateError] = useState("");
  const cells = useMemo(() => buildCells(cursor.year, cursor.month), [cursor]);

  function show() {
    const viewing = value || initial;
    const parts = parseIso(viewing);
    setCursor({ year: parts.year, month: parts.month });
    if (pickYear && !value) {
      setDraft("");
      setTyped({ day: "", month: "", year: "" });
    } else {
      setDraft(viewing);
      setTyped(splitDate(viewing));
    }
    setDateError("");
    setOpen(true);
  }

  function applyTyped(next) {
    setTyped(next);
    if (!next.day && !next.month && !next.year) {
      setDraft("");
      setDateError("");
      return;
    }
    const iso = dateFromTyped(next);
    if (!iso || !allowed(iso, pickYear)) {
      setDraft("");
      if (iso && !allowed(iso, pickYear)) {
        setDateError(pickYear ? "Birth date cannot be after today" : "Departure cannot be before today");
      } else {
        setDateError(next.day && next.month && next.year ? "Enter a real date" : "");
      }
      return;
    }
    const parts = parseIso(iso);
    setDraft(iso);
    setDateError("");
    setCursor({ year: parts.year, month: parts.month });
  }

  function shiftMonth(amount) {
    const next = new Date(Date.UTC(cursor.year, cursor.month - 1 + amount, 1));
    setCursor({ year: next.getUTCFullYear(), month: next.getUTCMonth() + 1 });
  }

  function confirm() {
    const iso = pickYear ? dateFromTyped(typed) : draft;
    if (!iso || !allowed(iso, pickYear)) {
      setDateError(!iso
        ? "Enter a real date"
        : pickYear
          ? "Birth date cannot be after today"
          : "Departure cannot be before today");
      return;
    }
    onChange(iso);
    setOpen(false);
  }

  useEffect(() => {
    if (!open) {
      return undefined;
    }
    function onPointerDown(event) {
      if (!field.current?.contains(event.target)) {
        setOpen(false);
      }
    }
    document.addEventListener("mousedown", onPointerDown);
    return () => document.removeEventListener("mousedown", onPointerDown);
  }, [open]);

  return (
    <div className="depart-field" ref={field}>
      <button
        type="button"
        className="depart-trigger"
        data-testid={testId}
        aria-label={embeddedLabel ? undefined : `${label}, ${value ? formatDepart(value, true) : emptyLabel}`}
        onClick={show}
      >
        {embeddedLabel && <span className="depart-label">{label}</span>}
        <strong>{value ? formatDepart(value, true) : emptyLabel}</strong>
      </button>
      {open && (
        <div className="calendar-pop" role="dialog" aria-label={label}>
          <p className="calendar-title">{monthLabel(cursor.year, cursor.month)}</p>
          <div className="calendar-head">
            <button type="button" onClick={() => shiftMonth(-1)} aria-label="Previous month">‹</button>
            {pickYear ? (
              <div className="calendar-jump">
                <input aria-label="Day" placeholder="DD" inputMode="numeric" value={typed.day} onChange={(event) => applyTyped({ ...typed, day: event.target.value })} />
                <input aria-label="Month" placeholder="MM" inputMode="numeric" value={typed.month} onChange={(event) => applyTyped({ ...typed, month: event.target.value })} />
                <input aria-label="Year" placeholder="YYYY" inputMode="numeric" value={typed.year} onChange={(event) => applyTyped({ ...typed, year: event.target.value })} />
              </div>
            ) : (
              <span />
            )}
            <button type="button" onClick={() => shiftMonth(1)} aria-label="Next month">›</button>
          </div>
          <div className="calendar-week">
            {WEEKDAYS.map((day) => <span key={day}>{day}</span>)}
          </div>
          <div className="calendar-grid">
            {cells.map((iso, index) => {
              if (!iso) {
                return <span key={`empty-${index}`} />;
              }
              const blocked = !allowed(iso, pickYear);
              return (
                <button
                  key={iso}
                  type="button"
                  data-date={iso}
                  disabled={blocked}
                  className={iso === draft ? "day selected" : "day"}
                  onClick={() => {
                    if (blocked) {
                      return;
                    }
                    const parts = parseIso(iso);
                    setDraft(iso);
                    setTyped(splitDate(iso));
                    setDateError("");
                    setCursor({ year: parts.year, month: parts.month });
                    if (!pickYear) {
                      onChange(iso);
                    }
                  }}
                >
                  {Number(iso.slice(-2))}
                </button>
              );
            })}
          </div>
          {dateError && <p className="error">{dateError}</p>}
          <button type="button" className="calendar-confirm" onClick={confirm}>{confirmLabel}</button>
        </div>
      )}
    </div>
  );
}
