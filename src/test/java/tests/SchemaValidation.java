package tests;

import io.restassured.module.jsv.JsonSchemaValidator;
import org.testng.annotations.Test;

import java.io.File;

import static io.restassured.RestAssured.given;

public class SchemaValidation {
    @Test
    public void validateBookingResponseSchema() {
        given()
                .contentType("application/json")
                .body("{\n" +
                        "    \"firstname\": \"John\",\n" +
                        "    \"lastname\": \"Doe\",\n" +
                        "    \"totalprice\": 150,\n" +
                        "    \"depositpaid\": true,\n" +
                        "    \"bookingdates\": {\n" +
                        "        \"checkin\": \"2026-01-01\",\n" +
                        "        \"checkout\": \"2026-01-10\"\n" +
                        "    }\n" +
                        "}")
                .when()
                .post("https://restful-booker.herokuapp.com/booking")
                .then()
                .statusCode(200)
                // ✨ One line validates entire response structure!
                .body(JsonSchemaValidator.matchesJsonSchema(
                        new File("src/test/resources/schemas/booking-response-schema.json")));
    }

}
