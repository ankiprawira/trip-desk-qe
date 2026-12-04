import { Link, Route, Routes, useLocation } from "react-router-dom";
import SearchPage from "./pages/SearchPage";
import ResultsPage from "./pages/ResultsPage";
import BookPage from "./pages/BookPage";
import PaymentPage from "./pages/PaymentPage";
import BookingsPage from "./pages/BookingsPage";

export default function App() {
  const { pathname } = useLocation();

  return (
    <div className="shell">
      <header className="top">
        <Link to="/" className="brand">Kelana</Link>
        {pathname === "/" && (
          <nav>
            <Link className="nav-bookings" to="/bookings">My bookings</Link>
          </nav>
        )}
      </header>
      <main>
        <Routes>
          <Route path="/" element={<SearchPage />} />
          <Route path="/results" element={<ResultsPage />} />
          <Route path="/book/:tripId" element={<BookPage />} />
          <Route path="/pay/:tripId" element={<PaymentPage />} />
          <Route path="/bookings" element={<BookingsPage />} />
        </Routes>
      </main>
    </div>
  );
}
