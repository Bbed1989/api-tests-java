import org.testng.annotations.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class BookingTest {

    @Test
    public void getBookingsReturnFirstName() {
        int bookindId =
        given()
                .baseUri("https://restful-booker.herokuapp.com")
                .when().get("/booking")
                .then()
                .statusCode(200)
                .body("bookingid", not(empty()))
                .extract().path("bookingid[0]");
        given()
                .baseUri("https://restful-booker.herokuapp.com")
                .accept("application/json")
                .pathParams("id", bookindId)
                .when().get("/booking/{id}")
                .then()
                .statusCode(200)
                .body("firstname", not(emptyOrNullString()));
    }
}
