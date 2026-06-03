package com.texasbbq.auth;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class AuthResourceTest {

    @Test
    void registerAndLogin_returnTokenAndUser() {
        String email = "novo+" + System.nanoTime() + "@bbq.tex";

        given()
                .contentType("application/json")
                .body(Map.of("name", "Novo Pitmaster", "email", email, "password", "segredo123"))
                .when().post("/api/auth/register")
                .then().statusCode(201)
                .body("token", notNullValue())
                .body("user.email", equalTo(email))
                .body("user.role", notNullValue());

        given()
                .contentType("application/json")
                .body(Map.of("email", email, "password", "segredo123"))
                .when().post("/api/auth/login")
                .then().statusCode(200)
                .body("token", notNullValue());
    }

    @Test
    void login_wrongPassword_returns401() {
        String email = "wrong+" + System.nanoTime() + "@bbq.tex";
        given()
                .contentType("application/json")
                .body(Map.of("name", "Tester", "email", email, "password", "segredo123"))
                .when().post("/api/auth/register")
                .then().statusCode(201);

        given()
                .contentType("application/json")
                .body(Map.of("email", email, "password", "errada"))
                .when().post("/api/auth/login")
                .then().statusCode(401);
    }

    @Test
    void register_duplicateEmail_returns409() {
        String email = "dup+" + System.nanoTime() + "@bbq.tex";
        Map<String, String> body = Map.of("name", "Dup", "email", email, "password", "segredo123");

        given().contentType("application/json").body(body)
                .when().post("/api/auth/register").then().statusCode(201);

        given().contentType("application/json").body(body)
                .when().post("/api/auth/register").then().statusCode(409);
    }

    @Test
    void me_withoutToken_returns401() {
        given().when().get("/api/auth/me").then().statusCode(401);
    }
}
