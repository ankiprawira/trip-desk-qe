package qe.tripdesk.ui.support;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import qe.tripdesk.ui.driver.Browser;
import qe.tripdesk.ui.driver.DriverFactory;

public abstract class UiTestBase {

  @BeforeEach
  void startBrowser() {
    Browser.set(DriverFactory.create());
  }

  @AfterEach
  void stopBrowser() {
    Browser.clear();
  }
}
