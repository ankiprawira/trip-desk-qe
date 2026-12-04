package qe.tripdesk.ui.driver;

import org.openqa.selenium.WebDriver;

public final class Browser {

  private static final ThreadLocal<WebDriver> CURRENT = new ThreadLocal<>();

  private Browser() {}

  public static void set(WebDriver driver) {
    CURRENT.set(driver);
  }

  public static WebDriver get() {
    WebDriver driver = CURRENT.get();
    if (driver == null) {
      throw new IllegalStateException("Browser is not started");
    }
    return driver;
  }

  public static void clear() {
    WebDriver driver = CURRENT.get();
    if (driver != null) {
      driver.quit();
    }
    CURRENT.remove();
  }
}
