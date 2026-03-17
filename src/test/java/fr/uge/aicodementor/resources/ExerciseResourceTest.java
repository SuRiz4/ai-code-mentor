package fr.uge.aicodementor.resources;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;

@QuarkusTest
public class ExerciseResourceTest {

  @Test
  public void testFullExerciseLifecycle() {
    int creatorId = given()
            .contentType(ContentType.JSON)
            .body("{\"firstName\": \"Henri\", \"lastName\": \"Coder\"}")
            .when().post("/teachers")
            .then()
            .statusCode(200)
            .extract().path("id");

    String exerciseJson = String.format("""
            {
                "difficulty": "L1",
                "description": "Calculer la somme.",
                "signature": "public int sum(int a, int b)",
                "solution": "public class Solution { public int sum(int a, int b) { return a + b; } }",
                "jUnit": "import org.junit.jupiter.api.Test;\\nimport static org.junit.jupiter.api.Assertions.assertEquals;\\npublic class SolutionTest {\\n    @Test\\n    void testSum() {\\n        assertEquals(4, new Solution().sum(2, 2));\\n    }\\n}",
                "creator": { "id": %d },
                "hints": {},
                "tags": ["ALGO"]
            }
            """, creatorId);

    int exerciseId = given()
            .contentType(ContentType.JSON)
            .body(exerciseJson)
            .when().post("/exercises")
            .then()
            .statusCode(200)
            .extract().path("id");

    given()
            .pathParam("id", exerciseId)
            .contentType(ContentType.JSON)
            .body("{\"solutionCode\": \"public class Solution { public int sum(int a, int b) { return a + b; } }\"}")
            .when().post("/exercises/{id}/submit")
            .then()
            .statusCode(200)
            .body("failed", is(0));

    given()
            .pathParam("id", 9999)
            .contentType(ContentType.JSON)
            .body("{\"solutionCode\": \"public class Solution {}\"}")
            .when().post("/exercises/{id}/submit")
            .then()
            .statusCode(404);
  }

  @Test
  public void testSubmitSolution_ExerciseNotFound() {
    given()
            .pathParam("id", 9999)
            .contentType(ContentType.JSON)
            .body(Map.of("solutionCode", "public class Solution {}"))
            .when().post("/exercises/{id}/submit")
            .then()
            .statusCode(404);
  }

  @Test
  public void testSubmitSolution_EmptyCode_BadRequest() {
    given()
            .pathParam("id", 1)
            .contentType(ContentType.JSON)
            .body(Map.of("solutionCode", ""))
            .when().post("/exercises/{id}/submit")
            .then()
            .statusCode(400)
            .body("error", is("Le champ 'solutionCode' est requis."));
  }
}