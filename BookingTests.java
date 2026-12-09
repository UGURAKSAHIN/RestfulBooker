package RestAssured;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.json.JSONObject;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import static org.hamcrest.Matchers.greaterThan;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class BookingTests {

    private static final String URL = "https://restful-booker.herokuapp.com";

    @Test
    public void testCreateBooking() {

        createBooking()
            .then()
            .body("booking.firstname", equalTo("Jim"))
            .body("booking.lastname", equalTo("Brown"))
            .body("booking.totalprice", equalTo(111))
            .body("booking.depositpaid", equalTo(true))
            .body("booking.bookingdates.checkin", equalTo("2025-03-11"))
            .body("booking.bookingdates.checkout", equalTo("2025-03-12"))
            .body("booking.additionalneeds", equalTo("Breakfast"));
    }
    @Test
    public void testGetBooking() {

        int bookingId = createBooking().jsonPath().getInt("bookingId");

        given()
            .baseUri(URL)
            .accept(ContentType.JSON)
            .pathParam("id",bookingId)
        .when()
            .get("booking/{Id}")
        .then()
            .log().ifValidationFails()
            .statusCode(200)
            .body("firstname", equalTo("Jim"))
            .body("lastname", equalTo("Brown"));
        
    }

    @Test
    public void testUpdateBooking(){
        int bookingId = createBooking().jsonPath().getInt("bookingId");
        JSONObject updatedBooking = bookingPayload( "Jerry", "Brick", 119, false, "2025-04-11", "2025-06-12", "Snack");

        given()
            .baseUri(URL)
                .auth().preemptive().basic("admin", "password123")
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .pathParam("id", bookingId)
                .body(updatedBooking.toString())
        .when()
                .put("/booking/{Id}")
        .then()
                .log().ifValidationFails()
                .statusCode(200)
                .body("firstname", equalTo("Jerry"))
                .body("lastname", equalTo("Brick"))
                .body("totalprice", equalTo(119))
                .body("depositpaid", equalTo(false))
                .body("bookingdates.checkin", equalTo("2025-04-11"))
                .body("bookingdates.checkout", equalTo("2025-06-12"))
                .body("additionalneeds", equalTo("Snack"));

        given()
            .baseUri(URL)
            .accept(ContentType.JSON)
            .pathParam("id",bookingId)

        .when()
            .get("/booking/{Id}")

        .then()
            .log().ifValidationFails()
            .statusCode(200)
            .body("firstname", equalTo("Jerry"))
            .body("lastname", equalTo("Brick"))
            .body("totalprice", equalTo(119));
             
}

    private Response createBooking() {
        JSONObject booking = bookingPayload(
                "Jim", "Brown", 111, true,
                "2025-03-11", "2025-03-12", "Breakfast"
        );

        return given()
                .baseUri(URL)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(booking.toString())
        .when()
                .post("/booking")
        .then()
                .log().ifValidationFails()
                .statusCode(200)
                .body("bookingid", greaterThan(0))
                .extract().response();
    }

    private JSONObject bookingPayload(
            String firstname, String lastname, int totalPrice, boolean depositPaid,
            String checkin, String checkout, String additionalNeeds
    ) {
        JSONObject bookingDates = new JSONObject()
                .put("checkin", checkin)
                .put("checkout", checkout);

        return new JSONObject()
                .put("firstname", firstname)
                .put("lastname", lastname)
                .put("totalprice", totalPrice)
                .put("depositpaid", depositPaid)
                .put("bookingdates", bookingDates)
                .put("additionalneeds", additionalNeeds);
    }
}
