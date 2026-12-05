package qe.tripdesk.ui.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import qe.tripdesk.ui.config.UiConfig;
import qe.tripdesk.ui.driver.Browser;

public abstract class BasePage {

  protected final WebDriver driver;
  private final WebDriverWait wait;

  protected BasePage() {
    this.driver = Browser.get();
    this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
  }

  protected void open(String path) {
    String base = UiConfig.baseUrl().replaceAll("/$", "");
    driver.get(base + path);
  }

  protected void click(By locator) {
    wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
  }

  protected void type(By locator, String value) {
    var field = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    field.clear();
    field.sendKeys(value);
  }

  protected void setDate(By locator, String isoDate) {
    var field = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    ((JavascriptExecutor) driver).executeScript(
        """
        const field = arguments[0];
        const value = arguments[1];
        const setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;
        setter.call(field, value);
        field.dispatchEvent(new Event('input', { bubbles: true }));
        field.dispatchEvent(new Event('change', { bubbles: true }));
        """,
        field,
        isoDate
    );
  }

  protected void selectByValue(By locator, String value) {
    var element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    new Select(element).selectByVisibleText(value);
  }

  protected String text(By locator) {
    return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getText();
  }

  public void pause(int milliseconds) {
    try {
      Thread.sleep(milliseconds);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new RuntimeException(e);
    }
  }
}
