package qe.tripdesk.ui.config;

public final class UiConfig {

  private UiConfig() {}

  public static String baseUrl() {
    return setting("baseUrl", "BASE_URL", "http://localhost:5174");
  }

  public static boolean headless() {
    return Boolean.parseBoolean(setting("headless", "HEADLESS", "false"));
  }

  private static String setting(String property, String env, String fallback) {
    String value = System.getProperty(property);
    if (value == null || value.isBlank()) {
      value = System.getenv(env);
    }
    return value == null || value.isBlank() ? fallback : value;
  }
}
