package qe.tripdesk.ui.pages;

import org.openqa.selenium.By;

public class PaymentPage extends BasePage {

  private final By PAY_BUTTON_XPATH = By.xpath("//button[@type='submit' and contains(text(), 'Pay')]");
  private final By CARD_NUMBER_XPATH = By.xpath("//label[starts-with(normalize-space(.), 'Card number')]/input");
  private final By EXPIRY_MONTH_XPATH = By.xpath("//input[@aria-label='Expiry month']");
  private final By EXPIRY_YEAR_XPATH = By.xpath("//input[@aria-label='Expiry year']");
  private By PAYMENT_METHOD_XPATH(String method){
    return By.xpath(String.format("//label[contains(@class, 'method')]/input[@value='%s']", method));
  }

  public void clickPay() {
    click(PAY_BUTTON_XPATH);
    pause(2000);
  }

  public void selectPaymentMethod(String paymentMethod) {
    click(PAYMENT_METHOD_XPATH(paymentMethod));
  }

  public void fillCard(String cardNumber, String expiryMonth, String expiryYear) {
    type(CARD_NUMBER_XPATH, cardNumber);
    type(EXPIRY_MONTH_XPATH, expiryMonth);
    type(EXPIRY_YEAR_XPATH, expiryYear);
  }
}
