import io.restassured.builder.RequestSpecBuilder;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.given;

public class BookingApi {

    private static final List<Integer> createdIds = new ArrayList<>();

    static final RequestSpecification bookingSpec = new RequestSpecBuilder()
            .setBaseUri(Config.baseUrl())
            .setContentType("application/json")
            .setAccept("application/json")
            .build();

    static String createToken() {
        String payload = """
        {
          "username": "%s",
          "password": "%s"
        }
        """.formatted(Config.userName(), Config.userPassword());

        return given()
                .spec(bookingSpec)
                .body(payload)
                .when()
                .post("/auth")
                .jsonPath().getString("token");
    }

    static Response getBooking(int id) {
        return given()
                .spec(bookingSpec)
                .pathParams("id", id)
                .when().get("/booking/{id}");
    }

    static Response createBooking(String payload) {
        Response response = given()
                .spec(bookingSpec)
                .body(payload)
                .when().post("/booking");
        if (response.statusCode() == 200) {
            createdIds.add(response.path("bookingid"));
        }
        return response;
    }

    static void cleanUp() {
        for (int id : createdIds) {
            deleteBooking(id);
        }
        createdIds.clear();
    }

    static Response updateBooking(String payload, int id) {
        return given()
                .spec(bookingSpec)
                .cookie("token", BookingApi.createToken())
                .pathParams("id", id)
                .body(payload)
                .when().put("/booking/{id}");
    }

    static Response deleteBooking(int id) {
        return given()
                .spec(bookingSpec)
                .cookie("token", BookingApi.createToken())
                .pathParams("id", id)
                .when()
                .delete("/booking/{id}");
    }
}
