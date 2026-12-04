import { useEffect, useRef, useState } from "react";
import { CITIES } from "../api";

export default function CityPicker({
  value,
  onChange,
  label,
  testId,
  confirmLabel,
  exclude
}) {
  const field = useRef(null);
  const [open, setOpen] = useState(false);
  const [draft, setDraft] = useState(value);

  function show() {
    setDraft(value);
    setOpen(true);
  }

  function confirm() {
    if (!draft || draft === exclude) {
      return;
    }
    onChange(draft);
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

  const selected = CITIES.find((city) => city.city === value);

  return (
    <div className="depart-field" ref={field}>
      <button
        type="button"
        className="depart-trigger"
        data-testid={testId}
        aria-label={selected ? `${label} ${selected.city} (${selected.code})` : label}
        onClick={show}
      >
        <strong>{selected ? `${selected.city} (${selected.code})` : "Select a city"}</strong>
      </button>
      {open && (
        <div className="calendar-pop city-pop" role="dialog" aria-label={label} data-testid={`${testId}-list`}>
          <p className="calendar-title">{label}</p>
          <div className="city-list">
            {CITIES.map((city) => {
              const blocked = city.city === exclude;
              return (
                <button
                  key={city.code}
                  type="button"
                  data-city={city.city}
                  disabled={blocked}
                  className={city.city === draft ? "city-option selected" : "city-option"}
                  onClick={() => {
                    if (!blocked) {
                      setDraft(city.city);
                    }
                  }}
                >
                  <strong>{city.city}</strong>
                  <span>{city.code}</span>
                </button>
              );
            })}
          </div>
          <button type="button" className="calendar-confirm" onClick={confirm}>{confirmLabel}</button>
        </div>
      )}
    </div>
  );
}
