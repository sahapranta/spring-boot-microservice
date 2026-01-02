import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

import io.restassured.RestAssured;

public class PatientIntegrationTest {
    @BeforeAll
    static void setUp() {
        RestAssured.baseURI = "http://localhost:4004/api";
    }

    @Test
    public void shouldReturnPatientWithValidToken() {
        Map<String, String> payload = new HashMap<>();
        payload.put("email", "testuser@test.com");
        payload.put("password", "password123");

        String token = given()
                .contentType("application/json")
                .body(payload)
                .when()
                .post("/auth/login")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .get("token");

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("patients")
                .then()
                .statusCode(200)
                .body("patients", notNullValue());
    }

}
