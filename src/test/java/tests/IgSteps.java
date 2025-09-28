package tests;

import base.BaseTest;
import helper.HelperClass;
import page.IgPage;

import java.time.Duration;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.testng.Assert;

public class IgSteps extends BaseTest {
    private Random random = new Random();

    // 🔹 Tap on the profile tab at the bottom navigation bar
    public void tapOnProfileTab() throws InterruptedException {
        HelperClass.pause(200); // short pause for UI stability
        driver.findElement(IgPage.profileTab).click();
        System.out.println("Tapped on Profile tab.");
    }

    // 🔹 Check if Instagram feed is currently visible
    public boolean isFeedVisible() {
        return driver.findElement(IgPage.feed).isDisplayed();
    }

    // 🔹 Check if profile page header is visible (used for reset validation)
    public boolean isProfilePageVisible() {
        return driver.findElement(IgPage.profileHeader).isDisplayed();
    }

    // 🔹 Tap on the "Following" button in your profile
    public void tapOnFollowingBtn() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(IgPage.followingBtn));
        btn.click();
        System.out.println("Tapped on the Following button.");
    }

    // 🔹 Reset navigation: Go to Profile → Following list → apply "Date followed: latest"
    private void resetToLatestFollowing(WebDriverWait wait) {
        try {
            tapOnProfileTab();
            tapOnFollowingBtn();

            // Open sort/filter menu
            By sortBtn = By.xpath("//XCUIElementTypeImage[@name='ig_icon_sort_pano_outline_24']");
            WebElement sort = wait.until(ExpectedConditions.elementToBeClickable(sortBtn));
            sort.click();
            System.out.println("⚙️ Opened Following sort/filter menu.");

            // Select "Date followed: latest" option
            By latestOption = By.xpath("//XCUIElementTypeCell[@name='Date followed: latest']");
            WebElement latest = wait.until(ExpectedConditions.elementToBeClickable(latestOption));
            latest.click();
            System.out.println("📂 Sorted Following list by Latest followed.");

            HelperClass.pause(1000); // allow list to refresh
        } catch (Exception e) {
            System.out.println("⚠️ Could not apply sort filter. Continuing with default order.");
        }
    }

    // 🔹 Scroll randomly through the Following list
    private void scrollRandomly(int maxScrolls, WebDriverWait wait, JavascriptExecutor js) {
        int scrollTimes = 1 + random.nextInt(maxScrolls); // choose a random scroll count
        for (int i = 0; i < scrollTimes; i++) {
            Map<String, Object> swipe = new HashMap<>();
            swipe.put("direction", "up"); // scroll upward
            js.executeScript("mobile: swipe", swipe);

            if (i == 0) {
                HelperClass.pause(1500); // first scroll needs longer pause
            } else {
                HelperClass.pause(100);   // subsequent scrolls are faster
            }
        }
    }

    // 🔹 Open a random user profile from the Following list
    private String openRandomUser(WebDriverWait wait, JavascriptExecutor js) {
        int screenWidth = driver.manage().window().getSize().width;
        int screenHeight = driver.manage().window().getSize().height;

        // Pick random coordinates in the visible part of the list
        int x = screenWidth / 4;
        int y = screenHeight / 3 + random.nextInt(screenHeight / 3);

        Map<String, Object> tap = new HashMap<>();
        tap.put("x", x);
        tap.put("y", y);
        js.executeScript("mobile: tap", tap);
        System.out.println("🎯 Tapped random user at: (" + x + "," + y + ")");

        // Wait until profile page loads (header with "Message" or follow button visible)
        By profileHeader = By.xpath("//*[contains(@label,'Message') or contains(@name,'follow-button')]");
        wait.until(ExpectedConditions.visibilityOfElementLocated(profileHeader));
        System.out.println("✅ Profile page opened.");

        // Try to extract username
        String username = "UnknownUser";
        try {
            WebElement usernameElement = wait.until(
                ExpectedConditions.presenceOfElementLocated(IgPage.userNameField)
            );
            username = usernameElement.getAttribute("name");
        } catch (Exception ignored) {}
        System.out.println("👤 Opened profile: " + username);

        return username;
    }

    // 🔹 Check if the opened user follows you back
    private boolean checkIfFollowsMe(WebDriverWait wait, String username, List<String> skippedUsers) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(IgPage.theirFollowingBtn)).click();

            // Wait until their following list loads
            By userListCell = By.xpath("//XCUIElementTypeCell");
            wait.until(ExpectedConditions.visibilityOfElementLocated(userListCell));
            System.out.println("📂 Opened " + username + "’s Following list.");

            // Look for your own account in their list
            WebElement me = driver.findElement(IgPage.myAccount);
            if (me.isDisplayed()) {
                skippedUsers.add(username);
                System.out.println("✅ " + username + " follows you. Skipping...");
                return true; // they follow you → don’t unfollow
            }
        } catch (Exception e) {
            System.out.println("❌ " + username + " does not follow you.");
        }
        return false;
    }

    // 🔹 Attempt to unfollow a user (handles both popup & no-popup cases)
    private boolean unfollowUser(WebDriverWait wait, String username) {
        try {
            // Ensure we are back on profile page before unfollow attempt
            By profileHeader = By.xpath("//*[contains(@label,'Message') or contains(@name,'follow-button')]");
            wait.until(ExpectedConditions.elementToBeClickable(IgPage.backBtn)).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(profileHeader));

            // Tap unfollow sequence
            wait.until(ExpectedConditions.elementToBeClickable(IgPage.followBtn)).click();
            wait.until(ExpectedConditions.elementToBeClickable(IgPage.unfollowBtn)).click();

            // Quick check for confirmation popup (if it exists, click it)
            try {
                WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(1));
                By unfollowConfirm = By.xpath("//XCUIElementTypeButton[@name='Unfollow']");
                WebElement confirmBtn = shortWait.until(ExpectedConditions.elementToBeClickable(unfollowConfirm));
                confirmBtn.click();
                System.out.println("🚫 Unfollowed user (with popup): " + username);
            } catch (TimeoutException te) {
                // No popup → assume unfollow already succeeded
                System.out.println("🚫 Unfollowed user (no popup): " + username);
            }

            return true; // counted as success

        } catch (Exception e) {
            System.out.println("⚠️ Could not unfollow " + username + " → trying Cancel/Reset.");

            try {
                // If stuck in popup, press Cancel
                By cancelBtn = By.xpath("//XCUIElementTypeButton[@name='Cancel']");
                WebElement cancel = wait.until(ExpectedConditions.elementToBeClickable(cancelBtn));
                cancel.click();
                System.out.println("❌ Cancel clicked. Returning to Following list...");

                // Reset navigation to continue
                tapOnProfileTab();
                tapOnFollowingBtn();
            } catch (Exception inner) {
                System.out.println("⚠️ Cancel button not found. Forcing reset...");
                try {
                    tapOnProfileTab();
                    tapOnFollowingBtn();
                } catch (Exception ignored) {}
            }

            return false; // ❌ failed attempt (not counted)
        }
    }

    // 🔄 Main orchestrator: Unfollows users until target is reached
    public Map<String, List<String>> unfollowUsers(int targetUnfollows, int maxScrolls) throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(12));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        int unfollowCount = 0;
        List<String> unfollowedUsers = new ArrayList<>();
        List<String> skippedUsers = new ArrayList<>();

        // Always start with latest-followed sort
        resetToLatestFollowing(wait);

        while (unfollowCount < targetUnfollows) {
            // Reset list & scroll to refresh user pool
            resetToLatestFollowing(wait);
            scrollRandomly(maxScrolls, wait, js);

            // Open random user profile
            String username = openRandomUser(wait, js);

            // Check if they follow back
            boolean followsMe = checkIfFollowsMe(wait, username, skippedUsers);

            // If not following back → attempt to unfollow
            if (!followsMe) {
                boolean unfollowed = unfollowUser(wait, username);
                if (unfollowed) {
                    unfollowedUsers.add(username);
                    unfollowCount++;
                    System.out.println("📉 Total unfollowed so far: " + unfollowCount);
                }
            }

            // Always return safely to Following list for next iteration
            try {
                tapOnProfileTab();
                Assert.assertTrue(isProfilePageVisible(), "Profile page not visible after reset.");
                tapOnFollowingBtn();
                System.out.println("🔄 Reset: Back to Profile tab & opened Following list.");
            } catch (Exception e) {
                System.out.println("⚠️ Reset failed, retrying...");
                try {
                    tapOnProfileTab();
                    tapOnFollowingBtn();
                } catch (Exception ignored) {}
            }

            // Small randomized pause to mimic human interaction
            HelperClass.pause(200 + random.nextInt(300));
        }

        // 🔹 Final summary at the end of execution
        System.out.println("\n================== SUMMARY ==================");
        System.out.println("✅ Unfollowed users (" + unfollowedUsers.size() + "): " + unfollowedUsers);
        System.out.println("⏭️ Skipped users (" + skippedUsers.size() + "): " + skippedUsers);
        System.out.println("=============================================\n");

        // Return results for external checks or reports
        Map<String, List<String>> result = new HashMap<>();
        result.put("unfollowed", unfollowedUsers);
        result.put("skipped", skippedUsers);
        return result;
    }

}
