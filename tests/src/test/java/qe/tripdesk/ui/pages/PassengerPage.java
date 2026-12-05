package qe.tripdesk.ui.pages;

import org.openqa.selenium.By;

public class PassengerPage extends BasePage {

  private final By TITLE_XPATH = By.xpath("//label[starts-with(normalize-space(.), 'Title')]/select");
  private final By FULLNAME_FIELD = By.xpath("//input[@name='passengerName']");
  private final By NATIONALITY_XPATH = By.xpath("//label[starts-with(normalize-space(.), 'Nationality')]/input");
  private final By ID_TYPE_XPATH = By.xpath("//label[starts-with(normalize-space(.), 'ID type')]/select");
  private final By ID_NUMBER_XPATH = By.xpath("//input[@name='idNumber']");
  private final By EMAIL_XPATH = By.xpath("//input[@name='email']");
  private final By PHONE_XPATH = By.xpath("//input[@name='phone']");
  private final By CONTINUE_BUTTON_XPATH = By.xpath("//button[text()='Continue to payment']");
  private final By BIRTH_DATE = By.xpath("//*[@data-testid='birth-date']");
  private final By BIRTH_DAY = By.xpath("//div[contains(@class,'calendar-pop')]//input[@aria-label='Day']");
  private final By BIRTH_MONTH = By.xpath("//div[contains(@class,'calendar-pop')]//input[@aria-label='Month']");
  private final By BIRTH_YEAR = By.xpath("//div[contains(@class,'calendar-pop')]//input[@aria-label='Year']");
  private final By CONFIRM_BIRTH_DATE = By.xpath("//button[normalize-space()='Confirm date of birth']");

  public void selectTitle(String value) {
    selectByValue(TITLE_XPATH, value);
  }

  public void fillFullname(String value) {
    type(FULLNAME_FIELD, value);
  }

  public void fillNationality(String value) {
    type(NATIONALITY_XPATH, value);
  }

  public void fillBirthDate(String isoDate) {
    String[] parts = isoDate.split("-");
    click(BIRTH_DATE);
    type(BIRTH_DAY, String.valueOf(Integer.parseInt(parts[2])));
    type(BIRTH_MONTH, String.valueOf(Integer.parseInt(parts[1])));
    type(BIRTH_YEAR, parts[0]);
    click(CONFIRM_BIRTH_DATE);
  }

  public void selectIdType(String value) {
    selectByValue(ID_TYPE_XPATH, value);
  }

  public void fillIdNumber(String value) {
    type(ID_NUMBER_XPATH, value);
  }

  public void fillEmail(String value) {
    type(EMAIL_XPATH, value);
  }

  public void fillPhone(String value) {
    type(PHONE_XPATH, value);
  }

  public void clickContinueToPayment() {
    click(CONTINUE_BUTTON_XPATH);
  }
}
