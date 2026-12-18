import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;
import static org.hamcrest.Matchers.*;

public class BookingTest {

    private static final String PAYLOAD = """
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

    private static final String UPDATED_PAYLOAD = """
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


    @Test
    public void getBookingsReturnFirstName() {
        int bookingId = BookingApi.createBooking(PAYLOAD).path("bookingid");
        BookingApi.getBooking(bookingId)
                .then()
                .statusCode(200)
                .body("firstname", not(emptyOrNullString()));
    }

    @Test
    public void postNewBooking() {
        Response response = BookingApi.createBooking(PAYLOAD);
        JsonPath expected = JsonPath.from(PAYLOAD);
        response.then()
                .statusCode(200)
                .body("booking.firstname", equalTo(expected.getString("firstname")))
                .body("booking.lastname", equalTo(expected.getString("lastname")))
                .body("booking.totalprice", equalTo(expected.getInt("totalprice")))
                .body("booking.depositpaid", equalTo(expected.getBoolean("depositpaid")))
                .body("booking.bookingdates.checkin", equalTo(expected.getString("bookingdates.checkin")))
                .body("booking.bookingdates.checkout", equalTo(expected.getString("bookingdates.checkout")));
    }

    @Test
    public void putBooking() {
        int bookingId = BookingApi.createBooking(PAYLOAD).path("bookingid");
        BookingApi.updateBooking(UPDATED_PAYLOAD, bookingId)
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
        int bookingId = BookingApi.createBooking(PAYLOAD).path("bookingid");
        BookingApi.deleteBooking(bookingId)
                .then()
                .statusCode(201);
        BookingApi.getBooking(bookingId)
                .then()
                .statusCode(404);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        BookingApi.cleanUp();
    }
}
