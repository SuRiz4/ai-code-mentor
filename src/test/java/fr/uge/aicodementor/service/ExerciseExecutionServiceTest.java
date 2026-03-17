package fr.uge.aicodementor.service;

import fr.uge.aicodementor.model.Exercise;
import fr.uge.aicodementor.model.Teacher;
import fr.uge.aicodementor.repository.ExerciseRepository;
import fr.uge.aicodementor.repository.TeacherRepository;
import fr.uge.aicodementor.resources.dto.TestResult;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

@QuarkusTest
public class ExerciseExecutionServiceTest {

  private final ExerciseExecutionService exerciseExecutionService;
  private final ExerciseRepository exerciseRepository;
  private final TeacherRepository teacherRepository;

  @Inject
  ExerciseExecutionServiceTest(ExerciseExecutionService exerciseExecutionService, TeacherRepository teacherRepository, ExerciseRepository exerciseRepository) {
    this.exerciseExecutionService = exerciseExecutionService;
    this.teacherRepository = teacherRepository;
    this.exerciseRepository = exerciseRepository;
  }

  @Test
  public void executeSolution_ShouldThrowNotFoundException_WhenExerciseDoesNotExist() {
    Assertions.assertThrows(NotFoundException.class, () -> {
      exerciseExecutionService.executeSolution(999L, "public class Solution {}");
    });
  }

  @Test
  @Transactional
  public void executeSolution_ShouldThrowIllegalArgumentException_WhenCodeDoesNotCompile() throws Exception {
    Teacher teacher = new Teacher("Jean", "Dupont");
    teacherRepository.add(teacher);

    Exercise exercise = new Exercise(
            "L1",
            "Description",
            "public void test()",
            "Solution",
            "public class SolutionTest {}",
            teacher
    );
    exerciseRepository.add(exercise, List.of());

    Assertions.assertThrows(IllegalArgumentException.class, () -> {
      exerciseExecutionService.executeSolution(exercise.getId(), "ceci n'est pas du code java");
    });
  }

  @Test
  @Transactional
  public void executeSolution_ShouldReturnTestResult_WhenSolutionIsCorrect() throws Exception {
    Teacher teacher = new Teacher("Expert", "Java");
    teacherRepository.add(teacher);

    String junitCode = """
            import org.junit.jupiter.api.Test;
            import static org.junit.jupiter.api.Assertions.assertTrue;
            public class SolutionTest {
                @Test
                void testSuccess() {
                    assertTrue(true);
                }
            }
            """;

    Exercise exercise = new Exercise(
            "L2",
            "Test execution",
            "public class Solution {}",
            "public class Solution {}",
            junitCode,
            teacher
    );
    exerciseRepository.add(exercise, List.of("UNIT_TEST"));

    TestResult result = exerciseExecutionService.executeSolution(exercise.getId(), "public class Solution {}");

    Assertions.assertNotNull(result);
    Assertions.assertEquals(0, result.failed());
  }
}