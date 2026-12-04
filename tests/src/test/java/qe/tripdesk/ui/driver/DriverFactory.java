package qe.tripdesk.ui.driver;

import java.time.Duration;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import qe.tripdesk.ui.config.UiConfig;

public final class DriverFactory {

  private DriverFactory() {}

  public static WebDriver create() {
    ChromeOptions options = new ChromeOptions();
    if (UiConfig.headless()) {
      options.addArguments("--headless=new");
    }
    options.addArguments("--window-size=1280,900");
    WebDriver driver = new ChromeDriver(options);
    driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
    return driver;
  }
}
