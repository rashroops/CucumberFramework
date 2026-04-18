package stepDefinitions;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.restassured.RestAssured;
import utils.TestContext;
public class Hooks {
    private TestContext context;

    // Constructor - Cucumber will inject TestContext
    public Hooks() {
        this.context = TestContext.getInstance();
    }

    @Before
    public void beforeScenario(Scenario scenario) {
        System.out.println("========================================");
        System.out.println("🚀 Starting Scenario: " + scenario.getName());
        System.out.println("📌 Tags: " + scenario.getSourceTagNames());
        System.out.println("========================================");

        // Setup RestAssured base URI
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
        System.out.println("✅ Base URI set: " + RestAssured.baseURI);

        // Clear previous scenario data
        context.clear();
        System.out.println("✅ Test context cleared");
    }

    @After
    public void afterScenario(Scenario scenario) {
        System.out.println("========================================");
        System.out.println("🏁 Finished: " + scenario.getName());
        System.out.println("📊 Status: " + scenario.getStatus());

        if (scenario.isFailed()) {
            System.out.println("❌ FAILED! Check logs for details.");

            // Optional: Attach screenshot or logs to report
            // byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            // scenario.attach(screenshot, "image/png", "failure_screenshot");
        } else {
            System.out.println("✅ PASSED!");
        }

        System.out.println("========================================\n");

        // Cleanup: Delete created test data if needed
        cleanupTestData();
    }

    @Before("@Auth")  // Conditional hook - runs only for scenarios tagged with @Auth
    public void beforeAuthScenario() {
        System.out.println("🔐 Authentication scenario - Special setup if needed");
    }

    @Before("@Smoke")  // Runs only for @Smoke tagged scenarios
    public void beforeSmokeTest() {
        System.out.println("💨 Smoke test - Running critical path test");
    }

    @After("@DeleteBooking")  // Conditional - cleanup for specific tag
    public void cleanupBooking() {
        Integer bookingId = context.getBookingId();
        if (bookingId != null) {
            System.out.println("🧹 Cleaning up booking ID: " + bookingId);
            // Delete logic here if needed
        }
    }

    private void cleanupTestData() {
        // Clean up any test data created during scenario
        // For now, just log
        Integer bookingId = context.getBookingId();
        if (bookingId != null) {
            System.out.println("ℹ️ Test created booking ID: " + bookingId);
            // In real projects, you might want to delete this
        }
    }
}
