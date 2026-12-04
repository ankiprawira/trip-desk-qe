package qe.tripdesk.ui.pages;

import org.openqa.selenium.By;

public class BookingsPage extends BasePage {

  private final By heading = By.tagName("h1");

  public void open() {
    open("/bookings");
  }

  public String heading() {
    return text(heading);
  }

  public boolean listsPassenger(String name) {
    return !driver.findElements(By.xpath("//li[contains(., '" + name + "')]")).isEmpty();
  }
}
