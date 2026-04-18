package stepDefinitions;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.*;
import io.restassured.response.Response;
import pojos.*;
import utils.ConfigReader;
import utils.SpecBuilder;
import utils.TestContext;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.*;
import static org.testng.Assert.*;

public class E2EBookingSteps {

    private TestContext context = TestContext.getInstance();
    private Booking bookingRequest;
    private BookingResponse bookingResponse;
    private Response response;

    @Given("I generate authentication token")
    public void generateToken() {
        String token = given()
                .spec(SpecBuilder.getRequestSpec())
                .body(AuthRequest.builder()
                        .username(ConfigReader.get("auth.username"))
                        .password(ConfigReader.get("auth.password"))
                        .build())
                .when()
                .post("/auth")
                .then()
                .statusCode(200)
                .extract().path("token");

        context.set("token", token);
        assertNotNull(token, "Token should not be null");
    }

    @When("I create a new booking with following details:")
    public void createBooking(DataTable dataTable) {
        List<Map<String, String>> data = dataTable.asMaps();
        Map<String, String> row = data.get(0);

        bookingRequest = Booking.builder()
                .firstname(row.get("firstname"))
                .lastname(row.get("lastname"))
                .totalprice(Integer.parseInt(row.get("totalprice")))
                .depositpaid(Boolean.parseBoolean(row.get("depositpaid")))
                .bookingDates(BookingDates.builder()
                        .checkin(row.get("checkin"))
                        .checkout(row.get("checkout"))
                        .build())
                .additionalneeds(row.get("additionalneeds"))
                .build();

        response = given()
                .spec(SpecBuilder.getRequestSpec())
                .body(bookingRequest)
                .when()
                .post("/booking")
                .then()
                .extract().response();

        bookingResponse = response.as(BookingResponse.class);
    }

    @Then("the booking should be created successfully")
    public void verifyBookingCreated() {
        assertEquals(response.getStatusCode(), 200);
        assertNotNull(bookingResponse.getBookingId());
    }

    @And("I save the booking ID for later use")
    public void saveBookingId() {
        context.set("bookingId", bookingResponse.getBookingId().toString());
    }

    @When("I fetch the created booking by ID")
    public void fetchBooking() {
        String bookingId = (String) context.get("bookingId");

        response = given()
                .spec(SpecBuilder.getRequestSpec())
                .pathParam("id", bookingId)
                .when()
                .get("/booking/{id}")
                .then()
                .extract().response();
    }

    @Then("the booking details should match the created data")
    public void verifyBookingDetails() {
        assertEquals(response.getStatusCode(), 200);
        Booking fetchedBooking = response.as(Booking.class);

        assertEquals(fetchedBooking.getFirstname(), bookingRequest.getFirstname());
        assertEquals(fetchedBooking.getLastname(), bookingRequest.getLastname());
        assertEquals(fetchedBooking.getTotalprice(), bookingRequest.getTotalprice());
    }

    @When("I update the booking with new price {int}")
    public void updateBookingPrice(int newPrice) {
        bookingRequest.setTotalprice(newPrice);

        response = given()
                .spec(SpecBuilder.getAuthRequestSpec((String) context.get("token")))
                .pathParam("id", context.get("bookingId"))
                .body(bookingRequest)
                .when()
                .put("/booking/{id}")
                .then()
                .extract().response();
    }

    @Then("the booking price should be updated to {int}")
    public void verifyUpdatedPrice(int expectedPrice) {
        assertEquals(response.getStatusCode(), 200);
        Booking updated = response.as(Booking.class);
        assertEquals(updated.getTotalprice(), Integer.valueOf(expectedPrice));
    }

    @When("I partially update firstname to {string}")
    public void partialUpdate(String newFirstname) {
        String body = String.format("{\"firstname\": \"%s\"}", newFirstname);

        response = given()
                .spec(SpecBuilder.getAuthRequestSpec((String) context.get("token")))
                .pathParam("id", context.get("bookingId"))
                .body(body)
                .when()
                .patch("/booking/{id}")
                .then()
                .extract().response();
    }

    @Then("the firstname should be {string}")
    public void verifyFirstname(String expected) {
        Booking updated = response.as(Booking.class);
        assertEquals(updated.getFirstname(), expected);
    }

    @When("I delete the booking")
    public void deleteBooking() {
        response = given()
                .spec(SpecBuilder.getAuthRequestSpec((String) context.get("token")))
                .pathParam("id", context.get("bookingId"))
                .when()
                .delete("/booking/{id}")
                .then()
                .extract().response();
    }

    @Then("the booking should not exist anymore")
    public void verifyDeletion() {
        assertTrue(response.getStatusCode() == 201 || response.getStatusCode() == 200);

        Response getResponse = given()
                .spec(SpecBuilder.getRequestSpec())
                .pathParam("id", context.get("bookingId"))
                .when()
                .get("/booking/{id}")
                .then()
                .extract().response();

        assertEquals(getResponse.getStatusCode(), 404);
    }
}