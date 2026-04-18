package stepDefinitions;
import io.cucumber.java.en.*;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import pojos.*;
import utils.TestContext;
import static io.restassured.RestAssured.*;
import static org.junit.Assert.*;
public class BookingSteps {
    private TestContext context;

    // Constructor - Get TestContext instance
    public BookingSteps() {
        this.context = TestContext.getInstance();
    }

    @Given("I have valid credentials")
    public void haveValidCredentials() {
        System.out.println("✅ Valid credentials ready (admin/password123)");
    }

    @When("I send a POST request to create auth token")
    public void createAuthToken() {
        AuthRequest authRequest = AuthRequest.builder()
                .username("admin")
                .password("password123")
                .build();
        Response response = given()
                .contentType(ContentType.JSON)
                .body(authRequest)
                .log().all()
                .when()
                .post("/auth")
                .then()
                .log().all()
                .extract().response();
        // Store in context for other steps to use
        context.setResponse(response);

        String token = response.path("token");
        context.setAuthToken(token);

        System.out.println("🔑 Auth token created and stored: " + token);
    }

    @Then("the response status code should be {int}")
    public void verifyStatusCode(int expectedCode) {
        Response response = context.getResponse();
        assertEquals(expectedCode, response.getStatusCode());
        System.out.println("✅ Status code verified: " + expectedCode);
    }

    @Then("the auth token should not be null")
    public void verifyTokenNotNull() {
        String token = context.getAuthToken();
        assertNotNull("Token should not be null", token);
        System.out.println("✅ Token verified: " + token);
    }

    @Given("I have booking details for {string} {string} with price {int}")
    public void createBookingDetails(String firstname, String lastname, int price) {
        Booking booking = Booking.builder()
                .firstname(firstname)
                .lastname(lastname)
                .totalprice(price)
                .depositpaid(true)
                .bookingDates(BookingDates.builder()
                        .checkin("2024-01-01")
                        .checkout("2024-01-10")
                        .build())
                .additionalneeds("Breakfast")
                .build();

        // Store in context
        context.setBookingRequest(booking);
        System.out.println("📝 Booking details created: " + firstname + " " + lastname);
    }

    @When("I send POST request to create booking")
    public void sendPostRequest() {
        Booking booking = context.getBookingRequest();

        Response response = given()
                .contentType(ContentType.JSON)
                .body(booking)
                .log().all()
                .when()
                .post("/booking")
                .then()
                .log().all()
                .extract().response();
        // Store response
        context.setResponse(response);

        // Deserialize and store
        BookingResponse bookingResponse = response.as(BookingResponse.class);
        context.setBookingResponse(bookingResponse);
        context.setBookingId(bookingResponse.getBookingId());

        System.out.println("✅ Booking created with ID: " + bookingResponse.getBookingId());
    }

    @Then("the booking should be created with ID")
    public void verifyBookingCreated() {
        Integer bookingId = context.getBookingId();
        assertNotNull("Booking ID should not be null", bookingId);
        System.out.println("✅ Booking ID verified: " + bookingId);
    }

    @Then("the firstname should be {string}")
    public void verifyFirstname(String expectedFirstname) {
        BookingResponse bookingResponse = context.getBookingResponse();
        assertEquals(expectedFirstname, bookingResponse.getBooking().getFirstname());
        System.out.println("✅ Firstname verified: " + expectedFirstname);
    }

    @Then("the lastname should be {string}")
    public void verifyLastname(String expectedLastname) {
        BookingResponse bookingResponse = context.getBookingResponse();
        assertEquals(expectedLastname, bookingResponse.getBooking().getLastname());
        System.out.println("✅ Lastname verified: " + expectedLastname);
    }

    @Given("I have an existing booking")
    public void createExistingBooking() {
        // Create booking using existing steps
        createBookingDetails("Existing", "User", 500);
        sendPostRequest();
        System.out.println("✅ Existing booking created for testing");
    }

    @When("I send GET request to fetch the booking")
    public void sendGetRequest() {
        Integer bookingId = context.getBookingId();

        Response response = given()
                .pathParam("id", bookingId)
                .log().all()
                .when()
                .get("/booking/{id}")
                .then()
                .log().all()
                .extract().response();
        context.setResponse(response);
        System.out.println("✅ GET request sent for booking ID: " + bookingId);
    }

    @Then("the booking details should be returned")
    public void verifyBookingDetailsReturned() {
        Response response = context.getResponse();
        Booking booking = response.as(Booking.class);

        assertNotNull("Firstname should not be null", booking.getFirstname());
        assertNotNull("Lastname should not be null", booking.getLastname());

        System.out.println("✅ Booking details retrieved: " + booking.getFirstname() + " " + booking.getLastname());
    }
}
