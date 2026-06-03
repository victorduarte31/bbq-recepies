package com.texasbbq.recipe;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class RecipeResourceTest {

    @Test
    void list_unauthenticated_returnsPage() {
        given().when().get("/api/recipes?page=0&size=5")
                .then().statusCode(200)
                .body("page", equalTo(0))
                .body("size", equalTo(5))
                .body("items", notNullValue())
                .body("total", notNullValue());
    }

    @Test
    void create_requiresAuthentication() {
        given().contentType("application/json").body(validInput())
                .when().post("/api/recipes")
                .then().statusCode(401);
    }

    @Test
    void crud_golden_path() {
        String token = registerAndGetToken("recipe-user");

        String createdId = given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body(validInput())
                .when().post("/api/recipes")
                .then().statusCode(201)
                .body("title", equalTo("Brisket Teste"))
                .extract().path("id");

        given().when().get("/api/recipes/" + createdId)
                .then().statusCode(200).body("id", equalTo(createdId));

        given()
                .header("Authorization", "Bearer " + token)
                .when().post("/api/recipes/" + createdId + "/like")
                .then().statusCode(200).body("likes", equalTo(1));

        given()
                .header("Authorization", "Bearer " + token)
                .when().post("/api/recipes/" + createdId + "/like")
                .then().statusCode(200).body("likes", equalTo(0));

        given()
                .header("Authorization", "Bearer " + token)
                .when().delete("/api/recipes/" + createdId)
                .then().statusCode(204);

        given().when().get("/api/recipes/" + createdId).then().statusCode(404);
    }

    @Test
    void update_byNonAuthor_returns401() {
        String authorToken = registerAndGetToken("author");
        String otherToken = registerAndGetToken("other");

        String id = given()
                .header("Authorization", "Bearer " + authorToken)
                .contentType("application/json").body(validInput())
                .when().post("/api/recipes")
                .then().statusCode(201).extract().path("id");

        given()
                .header("Authorization", "Bearer " + otherToken)
                .contentType("application/json").body(validInput())
                .when().put("/api/recipes/" + id)
                .then().statusCode(401);
    }

    private String registerAndGetToken(String prefix) {
        String email = prefix + "+" + System.nanoTime() + "@bbq.tex";
        return given()
                .contentType("application/json")
                .body(Map.of("name", prefix, "email", email, "password", "segredo123"))
                .when().post("/api/auth/register")
                .then().statusCode(201).extract().path("token");
    }

    private Map<String, Object> validInput() {
        return Map.of(
                "title", "Brisket Teste",
                "description", "Descricao",
                "cut", "Peito bovino",
                "method", "smoked",
                "difficulty", "hard",
                "prepTimeMin", 10,
                "cookTimeMin", 600,
                "servings", 8,
                "ingredients", List.of("sal", "pimenta"),
                "steps", List.of("temperar", "defumar")
        );
    }
}
