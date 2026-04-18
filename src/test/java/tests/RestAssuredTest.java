package tests;

import io.restassured.RestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import org.junit.BeforeClass;
import org.junit.Test;

import static io.restassured.RestAssured.given;

public class RestAssuredTest {

    @BeforeClass
    public static void setup() {
        // Global request spec
        RestAssured.requestSpecification = new RequestSpecBuilder()
                .setBaseUri("https://restful-booker.herokuapp.com")
                .setContentType("application/json")
                .build();

        // Global response spec
        RestAssured.responseSpecification = new ResponseSpecBuilder()
                .expectStatusCode(200)
                .expectContentType("application/json")
                .build();
    }

    @Test
    public void test1() {
        // No need to specify baseURI, contentType, statusCode!
        given().when().get("/booking/1");
    }
}
