package runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
    features = "src/test/resources/features",
    glue = {"stepDefinitions", "hooks"},   // include hooks package
    plugin = {"pretty", "html:target/cucumber-report.html"},
    tags = "@test3"  // run only @test3 scenarios
)
public class TestRunner extends AbstractTestNGCucumberTests {
}
