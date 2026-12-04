package qe.tripdesk.ui.pages;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.openqa.selenium.By;

import static java.lang.Thread.sleep;

public class SearchPage extends BasePage {

  private final By SEARCH_BUTTON_XPATH = By.xpath("//button[normalize-space()='Search']");
  private final By ORIGIN_FIELD_XPATH = By.xpath("//button[@data-testid='origin']");
  private By CITY_OPTION_XPATH(String city) {
    return By.xpath(String.format(
        "//*[contains(@data-testid,'-list')]//button[contains(@class,'city-option')and @data-city='%s']", city
    ));
  }
  private final By CONFIRM_BUTTON_XPATH = By.xpath("//button[contains(text(),'Confirm')]");
  private final By DESTINATION_FIELD_XPATH = By.xpath("//button[@data-testid='destination']");
  private final By DATE_FIELD_XPATH = By.xpath("//button[@data-testid='depart-date']");
  private By DATE_BUTTON_XPATH(String date) {
    return By.xpath(String.format("//*[@class='calendar-pop']//*[@class='calendar-grid']/button[@data-date='%s']", date));
  }

  public void open() {
    open("/");
    pause(2500);
  }

  public void selectOriginCity(String origin) {
    click(ORIGIN_FIELD_XPATH);
    pause(500);
    click(CITY_OPTION_XPATH(origin));
    click(CONFIRM_BUTTON_XPATH);
  }

  public void selectDestinationCity(String destination) {
    click(DESTINATION_FIELD_XPATH);
    pause(500);
    click(CITY_OPTION_XPATH(destination));
    click(CONFIRM_BUTTON_XPATH);
  }

  private String getTodayDate(){
    return LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
  }

  public void selectDate() {
    String date = getTodayDate();
    click(DATE_FIELD_XPATH);
    pause(500);
    click(DATE_BUTTON_XPATH(date));
    click(CONFIRM_BUTTON_XPATH);
  }

  public void clickSearch() {
    click(SEARCH_BUTTON_XPATH);
    pause(2500);
  }

  public void origin(String city) {
    click(By.cssSelector("[data-testid='origin']"));
    click(By.cssSelector("[data-testid='origin-list'] [data-city='" + city + "']"));
    click(By.xpath("//button[normalize-space()='Confirm origin']"));
  }

  public void destination(String city) {
    click(By.cssSelector("[data-testid='destination']"));
    click(By.cssSelector("[data-testid='destination-list'] [data-city='" + city + "']"));
    click(By.xpath("//button[normalize-space()='Confirm destination']"));
  }

  public void date(String isoDate) {
    click(By.cssSelector("[data-testid='depart-date']"));
    click(By.cssSelector("[data-date='" + isoDate + "']"));
    click(By.xpath("//button[normalize-space()='Confirm departure date']"));
  }

  public void search() {
    click(SEARCH_BUTTON_XPATH);
  }
}
