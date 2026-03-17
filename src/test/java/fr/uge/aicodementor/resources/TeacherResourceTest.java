package fr.uge.aicodementor.resources;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;

@QuarkusTest
public class TeacherResourceTest {

  @Test
  public void testAddAndFindTeacher() {
    String teacherJson = """
                {
                    "firstName": "Gerard",
                    "lastName": "Java",
                    "email": "g.java@uge.fr"
                }
                """;
    int id = given()
            .contentType(ContentType.JSON)
            .body(teacherJson)
            .when().post("/teachers")
            .then()
            .statusCode(200)
            .body("firstName", is("Gerard"))
            .extract().path("id");

    given()
            .pathParam("id", id)
            .when().get("/teachers/{id}")
            .then()
            .statusCode(200)
            .body("lastName", is("Java"));
  }

  @Test
  public void testSearchTeacher() {
    given()
            .queryParam("firstName", "Gerard")
            .queryParam("lastName", "Java")
            .when().get("/teachers/search")
            .then()
            .statusCode(200);
  }

  @Test
  public void testVerifySolutionCompilation() {
    String req = "{\"solution\": \"public class Solution {}\"}";

    given()
            .contentType(ContentType.JSON)
            .body(req)
            .when().post("/teachers/verify-solution")
            .then()
            .statusCode(200)
            .body("success", is(true));
  }
}