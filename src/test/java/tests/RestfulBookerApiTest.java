package tests;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.annotations.Test;

// practice with this site - https://restful-booker.herokuapp.com/apidoc/index.html#api-Booking-GetBookings

public class RestfulBookerApiTest {
    @Test
    public void test_GetAllBookings() {
        // Test code to get all bookings

        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
        Response response = RestAssured
                .given()
                .when()
                .get("/booking")
                .then()
                .statusCode(200)
                .extract()
                .response();

        System.out.println("Response: " + response.asString());
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Time taken: " + response.getTime() + " ms");

    }

    @Test
    public void test_GetSingleBooking() {
        // Test code to get a single booking by ID

        int bookingId = 1; // Example booking ID
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
        Response response = RestAssured
                .given()
                .when()
                .get("/booking/" + bookingId)
                .then()
                .statusCode(200)
                .extract()
                .response();

        System.out.println("Response: " + response.asString());
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Time taken: " + response.getTime() + " ms");
    }
}
