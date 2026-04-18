package tests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pojos.*;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;

public class RestfulBookerPojoTest {
    private static String token;

    @BeforeClass
    public void setup() {
        // Any setup code if needed
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
    }

    @Test
    public void test01_createTokenWithPOJO() {
        System.out.println("TEST 1: Creating Auth Token using POJOs");
        // SERIALIZATION: Java Object → JSON
        AuthRequest authRequest = AuthRequest.builder()
                .username("admin")
                .password("password123")
                .build();

        // DESERIALIZATION: JSON → Java Object
        AuthResponse authResponse =
                given()
                        .header("Content-Type", "application/json")
                        .body(authRequest)
                        .when()
                        .post("/auth")
                        .then()
                        .statusCode(200)
                        .extract()
                        .as(AuthResponse.class);        // RestAssured deserializes to POJO

        token = authResponse.getToken();
        assertNotNull(token, "Token should not be null");
        System.out.println("Token: " + token);
    }

    @Test
    public void test02_createBookingWithPOJO() {
        System.out.println("\nTEST 2: Creating Booking using POJOs");
        // Build nested BookingDates
        BookingDates bookingDates = BookingDates.builder()
                .checkin("2023-10-01")
                .checkout("2023-10-10")
                .build();

        // Build Booking with nested object
        Booking booking = Booking.builder()
                .firstname("John")
                .lastname("Doe")
                .totalprice(5000)
                .depositpaid(true)
                .bookingDates(bookingDates) // Set nested object
                .additionalneeds("Breakfast")
                .build();
        System.out.println("Booking Object: " + booking);

        // Send request
        BookingResponse response = given()
                .contentType(ContentType.JSON)
                .body(booking)
                .log().all()
                .when()
                .post("/booking")
                .then()
                .log().all()
                .statusCode(200)
                .extract()
                .as(BookingResponse.class);

        // Assert using POJO getters
        assertNotNull(response.getBookingId(), "Booking ID should not be null");
        assertEquals("John", response.getBooking().getFirstname(), "First name should match");
        assertEquals("Doe", response.getBooking().getLastname());
        assertEquals(Integer.valueOf(5000), response.getBooking().getTotalprice());

        System.out.println("Created Booking ID: " + response.getBookingId());
    }

    @Test
    public void test03_getBookingDeserialize() {
        System.out.println("\nTEST 3: GET Booking and Deserialize");

        // GET booking (use any existing booking ID, e.g., 1)
        Booking booking = given()
                .pathParam("id", 1)
                .log().all()
                .when()
                .get("/booking/{id}")
                .then()
                .log().all()
                .statusCode(200)
                .extract()
                .as(Booking.class);  // Deserialize directly to Booking

        // Now we can use POJO methods
        System.out.println("Firstname: " + booking.getFirstname());
        System.out.println("Price: " + booking.getTotalprice());
        System.out.println("Full Booking: " + booking);
    }
    }

