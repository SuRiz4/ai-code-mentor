package fr.uge.aicodementor.resources;

import fr.uge.aicodementor.model.Student;
import fr.uge.aicodementor.repository.StudentRepository;
import fr.uge.aicodementor.resources.dto.StudentDto;
import io.quarkus.narayana.jta.QuarkusTransaction; // <--- IMPORT IMPORTANT
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

@QuarkusTest
public class StudentResourceTest {

  private final StudentRepository repository;
  private final EntityManager em;

  @Inject
  public StudentResourceTest(StudentRepository repository, EntityManager em) {
    this.repository = repository;
    this.em = em;
  }

  @BeforeEach
  @Transactional
  public void setup() {
    em.createQuery("DELETE FROM Student").executeUpdate();
  }

  @Test
  @DisplayName("Devrait ajouter un étudiant (POST)")
  public void testAdd() {
    StudentDto dto = new StudentDto(null, "Jean", "Dupont");

    given()
            .contentType(ContentType.JSON)
            .body(dto)
            .when()
            .post("/students")
            .then()
            .statusCode(200)
            .body("firstName", is("Jean"))
            .body("lastName", is("Dupont"));
  }

  @Test
  @DisplayName("Devrait trouver un étudiant par ID (GET)")
  public void testFindById() {
    Student s = new Student("Marie", "Curie");
    QuarkusTransaction.requiringNew().run(() -> {
      repository.add(s);
    });

    given()
            .pathParam("id", s.getId())
            .when()
            .get("/students/{id}")
            .then()
            .statusCode(200)
            .body("firstName", is("Marie"))
            .body("lastName", is("Curie"));
  }

  @Test
  @DisplayName("Devrait chercher par nom et prénom (GET /search)")
  public void testSearch() {
    Student s = new Student("Albert", "Einstein");
    QuarkusTransaction.requiringNew().run(() -> {
      repository.add(s);
    });

    given()
            .queryParam("firstName", "Albert")
            .queryParam("lastName", "Einstein")
            .when()
            .get("/students/search")
            .then()
            .statusCode(200)
            .body("firstName", is("Albert"))
            .body("lastName", is("Einstein"));
  }

  @Test
  @DisplayName("Devrait retourner 404 si l'ID n'existe pas")
  public void testNotFound() {
    given()
            .pathParam("id", 9999L)
            .when()
            .get("/students/{id}")
            .then()
            .statusCode(404);
  }
}