# RestfulBooker API Tests

An API test project for the [Restful Booker demo API](https://restful-booker.herokuapp.com/apidoc/index.html), written in Java with REST Assured and JUnit 5. It covers booking creation, retrieval, updates, and the authentication endpoint. The update scenario reads the booking back to check that the changes were saved.

## Test coverage

| Scenario | Endpoint | Checks |
| --- | --- | --- |
| Create a booking | `POST /booking` | HTTP 200, a positive booking ID, and expected fields in the response |
| Retrieve a booking | `GET /booking/{id}` | HTTP 200 and guest details for a booking created within the test |
| Update a booking | `PUT /booking/{id}` | Authenticated update, expected response fields, and a follow-up `GET` to verify saved values |
| Request an auth token | `POST /auth` | HTTP 200 and a JSON response; the test extracts the token |

## Prerequisites

- JDK 23, matching the current `pom.xml`
- Apache Maven
- Network access to the public Restful Booker demo API

## Run locally

1. Move `BookingTests.java` and `AuthenticationTest.java` to `src/test/java/RestAssured/`. Rename the public authentication class to `AuthenticationTest` to match its filename.
2. In `BookingTests.java`, add `import static org.hamcrest.Matchers.greaterThan;` and change both `getInt("bookingId")` calls to `getInt("bookingid")`.
3. Ensure the POM includes the JUnit Jupiter engine and a Maven Surefire version that supports JUnit 5. Use the same JDK in CI as in the POM.

After applying those fixes, run:

```bash
git clone https://github.com/UGURAKSAHIN/RestfulBooker.git
cd RestfulBooker
mvn -B -DfailIfNoTests=true test
```

If you are working in an existing checkout, skip the clone step. Check the Maven summary for a nonzero test count. Surefire reports are written to `target/surefire-reports/` when tests run.

## Test data

Read and update scenarios create their own bookings, so they do not depend on test order or fixed booking IDs. The public API is shared and [resets its data periodically](https://github.com/mwinteringham/restful-booker), so a reset during a run can invalidate a booking created moments earlier.

## License

[Apache License 2.0](LICENSE)
