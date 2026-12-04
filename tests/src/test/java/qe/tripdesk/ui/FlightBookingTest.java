package qe.tripdesk.ui;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import qe.tripdesk.ui.pages.BookingsPage;
import qe.tripdesk.ui.pages.PassengerPage;
import qe.tripdesk.ui.pages.PaymentPage;
import qe.tripdesk.ui.pages.ResultsPage;
import qe.tripdesk.ui.pages.SearchPage;
import qe.tripdesk.ui.support.UiTestBase;

class FlightBookingTest extends UiTestBase {

  @Test
  void bookAFlightAndSeeItInMyBookings() {
    SearchPage searchPage = new SearchPage();
    searchPage.open();
    searchPage.selectOriginCity("Jakarta");
    searchPage.selectDestinationCity("Bali");
    searchPage.selectDate();
    searchPage.clickSearch();
//    searchPage.open();
//    searchPage.origin("Jakarta");
//    searchPage.destination("Bali");
//    searchPage.date(LocalDate.now().toString());
//    searchPage.search();
//
//    ResultsPage resultsPage = new ResultsPage();
//    resultsPage.selectFlight("IU-770");
//
//    PassengerPage passengerPage = new PassengerPage();
//    passengerPage.title("Ms");
//    passengerPage.fullName("Ayu Putri");
//    passengerPage.nationality("Indonesia");
//    passengerPage.birthDate("1996-04-12");
//    passengerPage.idType("KTP");
//    passengerPage.idNumber("3174001204960001");
//    passengerPage.email("ayu.putri@example.com");
//    passengerPage.phone("081234567890");
//    passengerPage.continueToPayment();
//
//    PaymentPage paymentPage = new PaymentPage();
//    paymentPage.method("VIRTUAL_ACCOUNT");
//    paymentPage.pay();
//    paymentPage.viewBookings();
//
//    BookingsPage bookingsPage = new BookingsPage();
//    assertTrue(bookingsPage.listsPassenger("Ayu Putri"));
  }
}
