package stepDefinitions;

import base.BaseTest;
import io.cucumber.java.After;
import io.cucumber.java.Before;

public class Hooks {

    @Before
    public void setUp() throws Exception {
        // Start iOS driver before each scenario
        System.out.println(">>> Starting iOS driver for scenario...");
        BaseTest.startDriver();
    }

    @After
    public void tearDown() throws InterruptedException {
        // Quit iOS driver after each scenario
        try {
			System.out.println(">>> Quitting iOS driver after scenario...");
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        Thread.sleep(200);
        BaseTest.quitDriver();
    }
}
