import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;
import io.restassured.response.ValidatableResponse;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.concurrent.ThreadLocalRandom;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class BookingTest {

    @BeforeClass
    public static void setup() {
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
    }

    public static String payload = """
        {
          "firstname": "Jim",
          "lastname": "Brown",
          "totalprice": 111,
          "depositpaid": true,
          "bookingdates": {
            "checkin": "2018-01-01",
            "checkout": "2019-01-01"
          }
        }
        """;

    @Test
    public void getBookingsReturnFirstName() {
        int bookingId = createBooking(payload).extract().path("bookingid");
        given()
                .accept("application/json")
                .pathParams("id", bookingId)
                .when().get("/booking/{id}")
                .then()
                .statusCode(200)
                .body("firstname", not(emptyOrNullString()));
    }

    @Test
    public void postNewBooking() {
        createBooking(payload);
    }

    @Test
    public void putBooking() {
        String updatedPayload = """
        {
          "firstname": "Peter",
          "lastname": "Parker",
          "totalprice": 222,
          "depositpaid": true,
          "bookingdates": {
            "checkin": "2026-01-08",
            "checkout": "2026-01-09"
          },
          "additionalneeds" : "Massage"
        }
        """;
        int bookingId = createBooking(payload).extract().path("bookingid");
        given()
                .contentType("application/json")
                .accept("application/json")
                .cookie("token", createToken())
                .pathParams("id", bookingId)
                .body(updatedPayload)
                .when().put("/booking/{id}")
                .then()
                .statusCode(200)
                .body("firstname", equalTo("Peter"))
                .body("lastname", equalTo("Parker"))
                .body("totalprice", equalTo(222))
                .body("depositpaid", equalTo(true))
                .body("bookingdates.checkin", equalTo("2026-01-08"))
                .body("bookingdates.checkout", equalTo("2026-01-09"));
    }

    @Test
    public void deleteBooking() {
        int bookingId = createBooking(payload).extract().path("bookingid");
        given()
                .cookie("token", createToken())
                .pathParams("id", bookingId)
                .when()
                .delete("/booking/{id}")
                .then()
                .statusCode(201);
        given()
                .accept("application/json")
                .pathParams("id", bookingId)
                .when().get("/booking/{id}")
                .then()
                .statusCode(404);
    }

    String createToken() {
        String payload = """
        {
          "username": "admin",
          "password": "password123"
        }
        """;
        return given()
                .contentType("application/json")
                .body(payload)
                .when()
                .post("/auth")
                .jsonPath().getString("token");
    }

    ValidatableResponse createBooking(String payload) {
        JsonPath expected = JsonPath.from(payload);
        return given()
                .contentType("application/json")
                .accept("application/json")
                .body(payload)
                .when().post("/booking")
                .then()
                .statusCode(200)
                .body("booking.firstname", equalTo(expected.getString("firstname")))
                .body("booking.lastname", equalTo(expected.getString("lastname")))
                .body("booking.totalprice", equalTo(expected.getInt("totalprice")))
                .body("booking.depositpaid", equalTo(expected.getBoolean("depositpaid")))
                .body("booking.bookingdates.checkin", equalTo(expected.getString("bookingdates.checkin")))
                .body("booking.bookingdates.checkout", equalTo(expected.getString("bookingdates.checkout")));
    }
}
