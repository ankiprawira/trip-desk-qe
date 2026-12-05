package qe.tripdesk.ui.pages;

import org.openqa.selenium.By;

public class PaymentPage extends BasePage {

  private final By PAY_BUTTON_XPATH = By.xpath("//button[@type='submit' and contains(text(), 'Pay')]");
  private By PAYMENT_METHOD_XPATH(String method){
    return By.xpath(String.format("//label[contains(@class, 'method')]/input[@value='%s']", method));
  }

  public void clickPay() {
    click(PAY_BUTTON_XPATH);
  }

  public void selectPaymentMethod(String paymentMethod) {
    click(PAYMENT_METHOD_XPATH(paymentMethod));
  }
}
