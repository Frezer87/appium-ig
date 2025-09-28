package stepDefinitions;

import base.BaseTest;
import io.cucumber.java.en.*;
import tests.IgSteps;

public class IgStepsDefintions extends BaseTest {

    IgSteps igSteps = new IgSteps();

    @Given("I start the iOS driver")
    public void i_start_the_ios_driver() throws Exception {
        startDriver();
    }

    @When("I launch the Instagram app")
    public void i_launch_the_instagram_app() {
        System.out.println("Instagram app launched successfully.");
    }

    @Then("I should land on the Instagram feed")
    public void i_should_land_on_the_instagram_feed() {
        assert igSteps.isFeedVisible();
    }

    @When("I tap on the Profile tab")
    public void i_tap_on_the_profile_tab() throws InterruptedException {
        igSteps.tapOnProfileTab();
    }

    @Then("I should see my profile page")
    public void i_should_see_my_profile_page() {
        assert igSteps.isProfilePageVisible();
    }

    @When("I tap on the Following button")
    public void i_tap_on_the_following_button() {
        igSteps.tapOnFollowingBtn();
    }

    @When("I unfollow exactly {int} users who don’t follow me back by scrolling down {int} times")
    public void i_unfollow_exactly_users(Integer targetUnfollows, Integer maxScrolls) throws InterruptedException {
        igSteps.unfollowUsers(targetUnfollows, maxScrolls);
    }
}
