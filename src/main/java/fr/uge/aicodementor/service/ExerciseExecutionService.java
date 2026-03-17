package fr.uge.aicodementor.service;

import fr.uge.aicodementor.model.Exercise;
import fr.uge.aicodementor.repository.ExerciseRepository;
import fr.uge.aicodementor.resources.dto.TestResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotFoundException;

import java.util.Objects;

@ApplicationScoped
public class ExerciseExecutionService {
  private final ExerciseRepository exerciseRepository;
  private final CodeCompiler codeCompiler;

  @Inject
  ExerciseExecutionService(ExerciseRepository exerciseRepository, CodeCompiler codeCompiler) {
    this.exerciseRepository = Objects.requireNonNull(exerciseRepository);
    this.codeCompiler = Objects.requireNonNull(codeCompiler);
  }

  public TestResult executeSolution(long exerciseId, String userCode) throws Exception {

    Exercise exercise = exerciseRepository.find(exerciseId);

    if (exercise == null) {
      throw new NotFoundException("Exercice non trouvé avec l'ID : " + exerciseId);
    }

    String junitCode = exercise.getJUnit();
    CodeCompiler.ValidationReport report = codeCompiler.validateFullExercise(
            userCode,
            junitCode,
            exercise.getHints()
    );
    if (report.testResult() == null) {
      throw new IllegalArgumentException("Erreur de compilation :\n" + report.message());
    }
    return report.testResult();
  }
}