export const CITIES = [
  { city: "Jakarta", code: "CGK" },
  { city: "Bali", code: "DPS" },
  { city: "Surabaya", code: "SUB" },
  { city: "Bandung", code: "BDO" },
  { city: "Yogyakarta", code: "YIA" }
];

const DRAFT_KEY = "tripdesk-passenger";

export function savePassenger(draft) {
  sessionStorage.setItem(DRAFT_KEY, JSON.stringify(draft));
}

export function loadPassenger() {
  const raw = sessionStorage.getItem(DRAFT_KEY);
  return raw ? JSON.parse(raw) : null;
}

export async function searchTrips(origin, destination, date) {
  const params = new URLSearchParams({ origin, destination, date });
  const response = await fetch(`/api/trips?${params}`);
  if (!response.ok) {
    throw new Error("Search failed");
  }
  return response.json();
}

export async function getTrip(id) {
  const response = await fetch(`/api/trips/${id}`);
  const payload = await response.json().catch(() => ({}));
  if (!response.ok) {
    throw new Error(payload.message || "Flight was not found");
  }
  return payload;
}

export async function createBooking(body) {
  const response = await fetch("/api/bookings", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body)
  });
  const payload = await response.json().catch(() => ({}));
  if (!response.ok) {
    throw new Error(payload.message || "Booking failed");
  }
  return payload;
}

export async function listBookings() {
  const response = await fetch("/api/bookings");
  if (!response.ok) {
    throw new Error("Could not load bookings");
  }
  return response.json();
}

export function formatMoney(cents) {
  return new Intl.NumberFormat("id-ID", {
    style: "currency",
    currency: "IDR",
    maximumFractionDigits: 0
  }).format(cents / 100);
}

const ZONES = {
  CGK: "Asia/Jakarta",
  DPS: "Asia/Makassar",
  SUB: "Asia/Jakarta",
  BDO: "Asia/Jakarta",
  YIA: "Asia/Jakarta"
};

export function formatTime(iso, code) {
  return new Intl.DateTimeFormat("en-GB", {
    hour: "2-digit",
    minute: "2-digit",
    hourCycle: "h23",
    timeZone: ZONES[code] || "Asia/Jakarta"
  }).format(new Date(iso));
}

export function formatDate(iso, code) {
  return new Intl.DateTimeFormat("en-GB", {
    weekday: "short",
    day: "numeric",
    month: "short",
    year: "numeric",
    timeZone: ZONES[code] || "Asia/Jakarta"
  }).format(new Date(iso));
}

export function durationLabel(departsAt, arrivesAt) {
  const minutes = Math.round((new Date(arrivesAt) - new Date(departsAt)) / 60000);
  const hours = Math.floor(minutes / 60);
  const rest = minutes % 60;
  return `${hours}h ${rest}m`;
}
