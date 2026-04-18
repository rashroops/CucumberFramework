package tests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class PostAndAuthApiTest {
    String token;
    @BeforeClass
            public void setup() {
    RestAssured.baseURI = "https://restful-booker.herokuapp.com";
    }
    @Test(priority = 1)
    public void test_CreateToken() {
        String requestBody = "{\n" +
                "    \"username\" : \"admin\",\n" +
                "    \"password\" : \"password123\"\n" +
                "}";
        token =given()
                .header("Content-Type", "application/json")
                .body(requestBody)
                .when()
                .post("https://restful-booker.herokuapp.com/auth")
                .then()
                .statusCode(200)
                .extract()
                .path("token");

        System.out.println("Generated Token: " + token);
    }

    @Test(priority = 2)
    public void test_CreateBooking(){
        String bookingRequestBody = "{\n" +
                "    \"firstname\" : \"Jim\",\n" +
                "    \"lastname\" : \"Brown\",\n" +
                "    \"totalprice\" : 111,\n" +
                "    \"depositpaid\" : true,\n" +
                "    \"bookingdates\" : {\n" +
                "        \"checkin\" : \"2018-01-01\",\n" +
                "        \"checkout\" : \"2019-01-01\"\n" +
                "    },\n" +
                "    \"additionalneeds\" : \"Breakfast\"\n" +
                "}";

        Response response = given()
                .header("Content-Type", "application/json")
                .header("Cookie", "token=" + token)
                .body(bookingRequestBody)
                .when()
                .post("/booking")
                .then()
                .statusCode(200)
                .extract()
                .response();

        int bookingId = response.path("bookingid");
        System.out.println("Created booking with ID: " + bookingId);
    }

    @Test(priority = 3)
    public void test_UpdateBookingPut(){
        // First create a booking
        String createBody = "{\"firstname\":\"Old\",\"lastname\":\"Name\",\"totalprice\":100,\"depositpaid\":true,\"bookingdates\":{\"checkin\":\"2026-01-01\",\"checkout\":\"2026-01-02\"}}";

        int bookingId = given()
                .contentType(ContentType.JSON)
                .body(createBody)
                .post("/booking")
                .then().extract().path("bookingid");

        // Now update it
        String updateBody = "{\"firstname\":\"Updated\",\"lastname\":\"User\",\"totalprice\":999,\"depositpaid\":false,\"bookingdates\":{\"checkin\":\"2026-03-01\",\"checkout\":\"2026-03-05\"}}";

        given()
                .contentType(ContentType.JSON)
                .header("Cookie", "token=" + token)
                .header("Authorization", "Basic YWRtaW46cGFzc3dvcmQxMjM=")  // Add this line
                .body(updateBody)
                .when()
                .put("/booking/" + bookingId)
                .then()
                .statusCode(200)
                .body("firstname", equalTo("Updated"))
                .body("totalprice", equalTo(999))
                .log().all();
    }

    @Test(priority = 4)
    public void test_PartialUpdate_PATCH() {
        // Create booking first
        String createBody = "{\"firstname\":\"Patch\",\"lastname\":\"Test\",\"totalprice\":200,\"depositpaid\":true,\"bookingdates\":{\"checkin\":\"2026-01-01\",\"checkout\":\"2026-01-02\"}}";

        int bookingId = given()
                .contentType(ContentType.JSON)
                .body(createBody)
                .post("/booking")
                .then().extract().path("bookingid");

        // Partial update - only firstname
        String patchBody = "{\"firstname\":\"PatchedName\"}";

        given()
                .contentType(ContentType.JSON)
                .header("Cookie", "token=" + token)
                .header("Authorization", "Basic YWRtaW46cGFzc3dvcmQxMjM=")
                .body(patchBody)
                .when()
                .patch("/booking/" + bookingId)
                .then()
                .statusCode(200)
                .body("firstname", equalTo("PatchedName"))
                .body("lastname", equalTo("Test"))  // Unchanged
                .log().all();
    }

    @Test(priority = 5)
    public void test_DeleteBooking() {
        // Create booking first
        String createBody = "{\"firstname\":\"Delete\",\"lastname\":\"Me\",\"totalprice\":50,\"depositpaid\":true,\"bookingdates\":{\"checkin\":\"2026-01-01\",\"checkout\":\"2026-01-02\"}}";

        int bookingId = given()
                .contentType(ContentType.JSON)
                .body(createBody)
                .post("/booking")
                .then().extract().path("bookingid");

        // Delete it
        given()
                .header("Cookie", "token=" + token)
                .header("Authorization", "Basic YWRtaW46cGFzc3dvcmQxMjM=")
                .when()
                .delete("/booking/" + bookingId)
                .then()
                .statusCode(201);

        // Verify deleted
        given()
                .get("/booking/" + bookingId)
                .then()
                .statusCode(404);

        System.out.println("Booking " + bookingId + " deleted successfully!");
    }
}



