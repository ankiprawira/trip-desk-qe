package qe.tripdesk.ui.pages;

import org.openqa.selenium.By;

public class ResultsPage extends BasePage {

  private final By heading = By.tagName("h1");

  public String route() {
    return text(heading);
  }

  public void selectFlight(String flightNumber) {
    click(By.xpath(
        "//li[contains(., '" + flightNumber + "')]//a[normalize-space()='Select']"
    ));
  }
}
