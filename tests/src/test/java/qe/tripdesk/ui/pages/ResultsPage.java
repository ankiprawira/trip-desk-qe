package qe.tripdesk.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public class ResultsPage extends BasePage {

  private final By heading = By.tagName("h1");
  private final By FLIGHT_CARD_XPATH(String flight) {
    return By.xpath(String.format("//li[contains(.,'%s')]", flight));
  }
  private final By SELECT_BUTTON_XPATH = By.xpath("//button[text()='Select']");

  public void selectFlight(String flightNumber){
    WebElement flightCard = driver.findElement(FLIGHT_CARD_XPATH(flightNumber));
    flightCard.findElement(SELECT_BUTTON_XPATH).click();
    pause(1000);
  }
}
