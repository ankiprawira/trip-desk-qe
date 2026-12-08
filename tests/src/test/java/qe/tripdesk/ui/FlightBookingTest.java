package qe.tripdesk.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import qe.tripdesk.ui.pages.BookingsPage;
import qe.tripdesk.ui.pages.PassengerPage;
import qe.tripdesk.ui.pages.PaymentPage;
import qe.tripdesk.ui.pages.ResultsPage;
import qe.tripdesk.ui.pages.SearchPage;
import qe.tripdesk.ui.support.UiTestBase;
import qe.tripdesk.dto.Passenger;

class FlightBookingTest extends UiTestBase {

  @Test
  @DisplayName("Book Flight Jakarta to Bali and see the paid bookings")
  void bookAFlightAndSeeItInMyBookings() {
    String flightNumber = "IU-770";
    String paymentMethod = "VIRTUAL_ACCOUNT";
    Passenger passenger = Passenger.builder()
        .title("Mr")
        .firstName("Anki")
        .lastName("Prawira")
        .nationality("Indonesia")
        .birthDate("2001-10-23")
        .idType("KTP")
        .idNumber("3174001204912345")
        .email("anki.prawira@example.com")
        .phone("081234567890")
        .build();

    SearchPage searchPage = new SearchPage();
    searchPage.open();
    searchPage.selectOriginCity("Jakarta");
    searchPage.selectDestinationCity("Bali");
    searchPage.selectDate();
    searchPage.clickSearch();

    ResultsPage resultsPage = new ResultsPage();
    resultsPage.selectFlight(flightNumber);

    PassengerPage passengerPage = new PassengerPage();
    passengerPage.selectTitle(passenger.getTitle());
    passengerPage.fillFullname(passenger.getFullName());
    passengerPage.fillNationality(passenger.getNationality());
    passengerPage.fillBirthDate(passenger.getBirthDate());
    passengerPage.selectIdType(passenger.getIdType());
    passengerPage.fillIdNumber(passenger.getIdNumber());
    passengerPage.fillEmail(passenger.getEmail());
    passengerPage.fillPhone(passenger.getPhone());
    passengerPage.clickContinueToPayment();

    PaymentPage paymentPage = new PaymentPage();
    paymentPage.selectPaymentMethod(paymentMethod);
    paymentPage.clickPay();

    searchPage.open();
    searchPage.clickMyBookings();

    BookingsPage bookingsPage = new BookingsPage();
    bookingsPage.assertBookingsPage();
    bookingsPage.assertFirstTripCard(passenger.getFullName(), flightNumber);

    bookingsPage.assertStoredBooking(
      passenger.getEmail(),
      passenger.getFullName(),
      flightNumber,
      paymentMethod);
    }

  @Test
  @DisplayName("Book Flight Jakarta to Surabaya and pay with e-wallet")
  void bookAFlightAndPayWithWallet() {
    String flightNumber = "QG-500";
    String paymentMethod = "WALLET";
    Passenger passenger = Passenger.builder()
        .title("Ms")
        .firstName("Sari")
        .lastName("Wijaya")
        .nationality("Indonesia")
        .birthDate("1998-04-12")
        .idType("KTP")
        .idNumber("3174001204987654")
        .email("sari.wijaya@example.com")
        .phone("081298765432")
        .build();

    SearchPage searchPage = new SearchPage();
    searchPage.open();
    searchPage.selectOriginCity("Jakarta");
    searchPage.selectDestinationCity("Surabaya");
    searchPage.selectDate();
    searchPage.clickSearch();

    ResultsPage resultsPage = new ResultsPage();
    resultsPage.selectFlight(flightNumber);

    PassengerPage passengerPage = new PassengerPage();
    passengerPage.selectTitle(passenger.getTitle());
    passengerPage.fillFullname(passenger.getFullName());
    passengerPage.fillNationality(passenger.getNationality());
    passengerPage.fillBirthDate(passenger.getBirthDate());
    passengerPage.selectIdType(passenger.getIdType());
    passengerPage.fillIdNumber(passenger.getIdNumber());
    passengerPage.fillEmail(passenger.getEmail());
    passengerPage.fillPhone(passenger.getPhone());
    passengerPage.clickContinueToPayment();

    PaymentPage paymentPage = new PaymentPage();
    paymentPage.selectPaymentMethod(paymentMethod);
    paymentPage.clickPay();

    searchPage.open();
    searchPage.clickMyBookings();

    BookingsPage bookingsPage = new BookingsPage();
    bookingsPage.assertBookingsPage();
    bookingsPage.assertFirstTripCard(passenger.getFullName(), flightNumber);

    bookingsPage.assertStoredBooking(
      passenger.getEmail(),
      passenger.getFullName(),
      flightNumber,
      paymentMethod);
  }

  @Test
  @DisplayName("Book Flight Jakarta to Bali and pay with credit card")
  void bookAFlightAndPayWithCard() {
    String flightNumber = "GA-402";
    String paymentMethod = "CARD";
    Passenger passenger = Passenger.builder()
        .title("Mrs")
        .firstName("Dewi")
        .lastName("Kusuma")
        .nationality("Indonesia")
        .birthDate("1995-07-08")
        .idType("KTP")
        .idNumber("3174001204954321")
        .email("dewi.kusuma@example.com")
        .phone("081211223344")
        .build();

    SearchPage searchPage = new SearchPage();
    searchPage.open();
    searchPage.selectOriginCity("Jakarta");
    searchPage.selectDestinationCity("Bali");
    searchPage.selectDate();
    searchPage.clickSearch();

    ResultsPage resultsPage = new ResultsPage();
    resultsPage.selectFlight(flightNumber);

    PassengerPage passengerPage = new PassengerPage();
    passengerPage.selectTitle(passenger.getTitle());
    passengerPage.fillFullname(passenger.getFullName());
    passengerPage.fillNationality(passenger.getNationality());
    passengerPage.fillBirthDate(passenger.getBirthDate());
    passengerPage.selectIdType(passenger.getIdType());
    passengerPage.fillIdNumber(passenger.getIdNumber());
    passengerPage.fillEmail(passenger.getEmail());
    passengerPage.fillPhone(passenger.getPhone());
    passengerPage.clickContinueToPayment();

    PaymentPage paymentPage = new PaymentPage();
    paymentPage.selectPaymentMethod(paymentMethod);
    paymentPage.fillCard("4111111111111111", "12", "28");
    paymentPage.clickPay();

    searchPage.open();
    searchPage.clickMyBookings();

    BookingsPage bookingsPage = new BookingsPage();
    bookingsPage.assertBookingsPage();
    bookingsPage.assertFirstTripCard(passenger.getFullName(), flightNumber);

    bookingsPage.assertStoredBooking(
      passenger.getEmail(),
      passenger.getFullName(),
      flightNumber,
      paymentMethod);
  }
}
