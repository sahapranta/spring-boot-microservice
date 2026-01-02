import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

import java.util.HashMap;
import java.util.Map;

import io.restassured.RestAssured;
import io.restassured.response.Response;

public class AuthIntegrationTest {
    @BeforeAll
    static void setUp() {
        RestAssured.baseURI = "http://localhost:4004/api/auth";
    }

    @Test
    public void shouldReturnOkWithValidToken() {
        // 1. Arrange 2. Act 3. Assert
        String loginPayload = """
                    {
                        "email": "testuser@test.com",
                        "password": "password123"
                    }
                """;

        Response response = given()
                .contentType("application/json")
                .body(loginPayload)
                .when()
                .post("/login")
                .then()
                .statusCode(200)
                .body("token", notNullValue())
                .extract()
                .response();

        System.out.println("Generated token: " + response.jsonPath().getString("token"));
    }

    @Test
    public void shouldReturnUnauthorizedOnInvalidLogin() {
        Map<String, String> payload = new HashMap<>();
        payload.put("email", "invalid_user@test.com");
        payload.put("password", "wrong_password");

        given()
                .contentType("application/json")
                .body(payload)
                .when()
                .post("/login")
                .then()
                .statusCode(401);
    }
}
