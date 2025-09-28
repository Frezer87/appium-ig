package base;

import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.SessionNotCreatedException;

import java.net.URL;

public class BaseTest {
    public static IOSDriver driver;

    /**
     * Start the Appium iOS driver with Instagram as the target app.
     * If the device is locked, Appium will attempt to unlock automatically
     * using the configured passcode. This method retries a few times to give
     * Appium enough time to unlock and start the session.
     */
    public static void startDriver() throws Exception {
        // Define capabilities for real device + Instagram app
        DesiredCapabilities caps = new DesiredCapabilities();
        caps.setCapability("platformName", "iOS");
        caps.setCapability("platformVersion", "17.5.1"); // adjust to your iOS version
        caps.setCapability("deviceName", "iPhone");
        caps.setCapability("udid", "00008120-001C25943AE0C01E"); // your device UDID
        caps.setCapability("automationName", "XCUITest");
        caps.setCapability("bundleId", "com.burbn.instagram"); // Instagram bundleId

        // Keep session state (don’t reset app every time)
        caps.setCapability("noReset", true);
        caps.setCapability("fullReset", false);

        // Unlock configuration (Appium will try to unlock automatically)
        caps.setCapability("unlockType", "passcode");
        caps.setCapability("unlockKey", "87704808");

        // Retry logic if phone is locked
        int retries = 6; // 6 attempts = ~30 seconds total
        int waitBetweenRetries = 5000; // 5 seconds between attempts

        for (int i = 1; i <= retries; i++) {
            try {
                System.out.println("Attempt " + i + " to start iOS driver...");
                driver = new IOSDriver(new URL("http://127.0.0.1:4723"), caps);
                System.out.println("✅ iOS driver started successfully. Instagram launched.");
                return; // success → exit loop
            } catch (SessionNotCreatedException e) {
                if (e.getMessage().contains("Locked")) {
                    System.err.println("🔒 Device is locked. Appium is attempting automatic unlock using passcode...");
                    if (i < retries) {
                        System.out.println("Retrying in " + (waitBetweenRetries / 1000) + " seconds...");
                        Thread.sleep(waitBetweenRetries);
                    } else {
                        throw new RuntimeException("❌ Device could not be unlocked automatically after multiple attempts.", e);
                    }
                } else {
                    // Some other error (not lock-related) → fail immediately
                    throw e;
                }
            }
        }
    }

    /**
     * Quit the Appium driver session safely.
     */
    public static void quitDriver() {
        if (driver != null) {
            driver.quit();
            System.out.println("🔻 iOS driver session quit.");
        }
    }
}
