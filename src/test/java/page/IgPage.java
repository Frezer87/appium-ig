package page;

import org.openqa.selenium.By;

public class IgPage {
    // Main elements
    public static By feed = By.xpath("//*[@name='main-feed']");
    public static By profileTab = By.xpath("//*[@name='profile-tab']");
    public static By profileHeader = By.xpath("//*[contains(@name,'profile-header') or contains(@label,'Profile')]");

    // Following
    public static By followingBtn = By.xpath("//*[@name='user-detail-header-following-button' or @label='Following']");
    public static By backBtn = By.xpath("(//XCUIElementTypeButton)[1]");

    // Profile actions
    public static By userNameField = By.xpath("(//XCUIElementTypeStaticText)[1]");
    public static By theirFollowingBtn = By.xpath("//*[@name='user-detail-header-following-button' or @label='Following']");
    public static By myAccount = By.xpath("//XCUIElementTypeOther[@name='frx_dc']");
    public static By followBtn = By.xpath("//XCUIElementTypeButton[@name='user-detail-header-follow-button']");
    public static By unfollowBtn = By.xpath("//XCUIElementTypeStaticText[@name='Unfollow']");
}
