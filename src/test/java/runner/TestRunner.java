package runner;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

@RunWith(Cucumber.class)
@CucumberOptions(
        features = "src/test/java/features",           // Path to feature files
        glue = {"stepDefinitions"},                     // Package with step definitions
        plugin = {
                "pretty",                                   // Console output
                "html:target/cucumber-reports/cucumber.html",   // HTML report
                "json:target/cucumber-reports/cucumber.json"    // JSON report
        },
        tags = "@Smoke",                                // Run only @Smoke tagged scenarios
        monochrome = true,                              // Readable console output
        dryRun = false                                  // false = run tests, true = just check steps
)
public class TestRunner {
    // This class will be empty - runner configuration is in annotations
}
