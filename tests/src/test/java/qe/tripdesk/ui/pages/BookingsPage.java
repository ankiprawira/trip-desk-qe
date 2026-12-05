package qe.tripdesk.ui.pages;

import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public class BookingsPage extends BasePage {

  private final By MY_BOOKINGS_HEADER_XPATH = By.xpath("//h1");
  private final By FIRST_TRIP_CARD = By.xpath("(//ul[contains(@class,'flights')]/li[contains(@class,'flight')])[1]");

  public void open() {
    open("/bookings");
  }

  public boolean listsPassenger(String name) {
    return !driver.findElements(By.xpath("//li[contains(., '" + name + "')]")).isEmpty();
  }

  public void assertBookingsPage(){
    WebElement titleHeader = driver.findElement(MY_BOOKINGS_HEADER_XPATH);
    String titleHeaderText = titleHeader.getText();
    Assertions.assertEquals("My bookings", titleHeaderText);
  }

  public void assertFirstTripCard(String passengerName, String flightNumber) {
    String cardText = text(FIRST_TRIP_CARD);
    Assertions.assertTrue(cardText.contains(passengerName), cardText);
    Assertions.assertTrue(cardText.contains(flightNumber), cardText);
  }
}
