package qe.tripdesk.ui.pages;

import org.openqa.selenium.By;

public class PassengerPage extends BasePage {

  private final By title = By.xpath("//label[starts-with(normalize-space(.), 'Title')]/select");
  private final By fullName = By.name("passengerName");
  private final By nationality = By.xpath("//label[starts-with(normalize-space(.), 'Nationality')]/input");
  private final By idType = By.xpath("//label[starts-with(normalize-space(.), 'ID type')]/select");
  private final By idNumber = By.name("idNumber");
  private final By email = By.name("email");
  private final By phone = By.name("phone");
  private final By continueToPayment = By.xpath("//button[normalize-space()='Continue to payment']");

  public void title(String value) {
    selectByValue(title, value);
  }

  public void fullName(String value) {
    type(fullName, value);
  }

  public void nationality(String value) {
    type(nationality, value);
  }

  public void birthDate(String isoDate) {
    String[] parts = isoDate.split("-");
    click(By.cssSelector("[data-testid='birth-date']"));
    type(By.cssSelector(".calendar-pop input[aria-label='Day']"), String.valueOf(Integer.parseInt(parts[2])));
    type(By.cssSelector(".calendar-pop input[aria-label='Month']"), String.valueOf(Integer.parseInt(parts[1])));
    type(By.cssSelector(".calendar-pop input[aria-label='Year']"), parts[0]);
    click(By.xpath("//button[normalize-space()='Confirm date of birth']"));
  }

  public void idType(String value) {
    selectByValue(idType, value);
  }

  public void idNumber(String value) {
    type(idNumber, value);
  }

  public void email(String value) {
    type(email, value);
  }

  public void phone(String value) {
    type(phone, value);
  }

  public void continueToPayment() {
    click(continueToPayment);
  }
}
