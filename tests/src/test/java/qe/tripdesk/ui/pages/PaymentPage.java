package qe.tripdesk.ui.pages;

import org.openqa.selenium.By;

public class PaymentPage extends BasePage {

  private final By pay = By.xpath("//button[starts-with(normalize-space(), 'Pay')]");
  private final By confirmation = By.tagName("h1");

  public void method(String paymentMethod) {
    click(By.cssSelector("input[name='paymentMethod'][value='" + paymentMethod + "']"));
  }

  public void pay() {
    click(pay);
  }

  public String confirmation() {
    return text(confirmation);
  }

  public void viewBookings() {
    click(By.xpath("//button[normalize-space()='View my bookings']"));
  }
}
