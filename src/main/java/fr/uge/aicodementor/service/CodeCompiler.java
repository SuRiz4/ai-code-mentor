package fr.uge.aicodementor.service;

import javax.tools.*;
import java.io.File;
import java.io.IOException;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import fr.uge.aicodementor.resources.dto.TestResult;
import jakarta.enterprise.context.ApplicationScoped;
import org.junit.platform.launcher.*;
import org.junit.platform.launcher.core.*;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;


@ApplicationScoped
public class CodeCompiler {

  private static final List<Pattern> FORBIDDEN_PATTERNS = List.of(
          Pattern.compile("System\\s*\\.\\s*exit"),
          Pattern.compile("Runtime\\s*\\.\\s*getRuntime"),
          Pattern.compile("ProcessBuilder")
  );

  public record ValidationReport(boolean success, String errorType, String message, TestResult testResult) {}

  public ValidationReport checkSolutionCompilation(String userCode) {
    Path tempDir = null;
    try {
      tempDir = setupFiles(userCode, null);
      String compileErrors = compileWithDiagnostics(tempDir, "Solution.java");

      if (!compileErrors.isEmpty()) {
        return new ValidationReport(false, "COMPILATION_ERROR", compileErrors, null);
      }
      return new ValidationReport(true, "OK", "Compilation réussie", null);
    } catch (Exception e) {
      return new ValidationReport(false, "SYSTEM_ERROR", e.getMessage(), null);
    } finally {
      deleteDirectory(tempDir);
    }
  }

  public ValidationReport validateFullExercise(String userCode, String testCode, Map<String, String> hints) {
    validateCodeSecurity(userCode);
    Path tempDir = null;
    try {
      tempDir = setupFiles(userCode, testCode);
      String compileErrors = compileWithDiagnostics(tempDir, "Solution.java", "SolutionTest.java");
      if (!compileErrors.isEmpty()) {
        return new ValidationReport(false, "COMPILATION_ERROR", compileErrors, null);
      }
      TestResult result = executeWithTimeout(tempDir, hints);

      if (result.failed() > 0) {
        return new ValidationReport(false, "TEST_FAILURE", "Echec des tests", result);
      }
      return new ValidationReport(true, "SUCCESS", "Validé", result);
    } catch (Exception e) {
      return new ValidationReport(false, "EXECUTION_ERROR", e.getMessage(), null);
    } finally {
      deleteDirectory(tempDir);
    }
  }

  private Path setupFiles(String userCode, String testCode) throws IOException {
    Path tempDir = Files.createTempDirectory("aicodementor-exec-");
    if (userCode != null) Files.writeString(tempDir.resolve("Solution.java"), userCode);
    if (testCode != null) Files.writeString(tempDir.resolve("SolutionTest.java"), testCode);
    return tempDir;
  }

  private String compileWithDiagnostics(Path tempDir, String... fileNames) {
    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
    StandardJavaFileManager fileManager = compiler.getStandardFileManager(diagnostics, null, null);

    List<File> filesToCompile = Arrays.stream(fileNames)
            .map(name -> tempDir.resolve(name).toFile())
            .toList();

    String classpath = System.getProperty("java.class.path");
    List<String> options = List.of("-d", tempDir.toString(), "-cp", classpath);

    boolean success = compiler.getTask(null, fileManager, diagnostics, options, null,
            fileManager.getJavaFileObjectsFromFiles(filesToCompile)).call();

    if (success) return "";
    return diagnostics.getDiagnostics().stream()
            .map(d -> String.format("Ligne %d: %s", d.getLineNumber(), d.getMessage(Locale.FRENCH)))
            .collect(Collectors.joining("\n"));
  }

  private TestResult executeWithTimeout(Path tempDir, Map<String, String> hints) throws Exception {
    ExecutorService executor = Executors.newSingleThreadExecutor();
    Future<TestResult> future = executor.submit(() -> executeTests(tempDir, hints));

    try {
      return future.get(5, TimeUnit.SECONDS);
    } catch (TimeoutException e) {
      future.cancel(true);
      throw new RuntimeException("Temps d'exécution dépassé (Boucle infinie probable).");
    } finally {
      executor.shutdownNow();
    }
  }

  private TestResult executeTests(Path tempDir, Map<String, String> hints) throws Exception {
    try (URLClassLoader loader = new URLClassLoader(new URL[]{tempDir.toUri().toURL()})) {
      Thread.currentThread().setContextClassLoader(loader);

      LauncherDiscoveryRequest request = buildDiscoveryRequest();
      SummaryGeneratingListener listener = executeLauncher(request);

      var summary = listener.getSummary();
      List<TestResult.TestFailure> failures = mapFailures(summary, hints);

      return new TestResult(
              summary.getTestsFoundCount(),
              summary.getTestsSucceededCount(),
              summary.getTestsFailedCount(),
              failures
      );
    }
  }


  private LauncherDiscoveryRequest buildDiscoveryRequest() {
    return LauncherDiscoveryRequestBuilder.request()
            .selectors(DiscoverySelectors.selectClass("SolutionTest"))
            .build();
  }

  private SummaryGeneratingListener executeLauncher(LauncherDiscoveryRequest request) {
    Launcher launcher = LauncherFactory.create();
    SummaryGeneratingListener listener = new SummaryGeneratingListener();
    launcher.registerTestExecutionListeners(listener);
    launcher.execute(request);
    return listener;
  }

  private List<TestResult.TestFailure> mapFailures(org.junit.platform.launcher.listeners.TestExecutionSummary summary, Map<String, String> hints) {
    return summary.getFailures().stream()
            .map(f -> {
              String rawName = f.getTestIdentifier().getDisplayName();
              String methodName = rawName.replace("()", "");
              String hint = (hints != null) ? hints.get(methodName) : null;

              return new TestResult.TestFailure(
                      methodName,
                      f.getException().getMessage(),
                      hint
              );
            })
            .toList();
  }

  private void validateCodeSecurity(String code) {
    for (Pattern pattern : FORBIDDEN_PATTERNS) {
      if (pattern.matcher(code).find()) throw new SecurityException("Code interdit détecté.");
    }
  }

  private void deleteDirectory(Path path) {
    try {
      if (path != null && Files.exists(path)) {
        try (Stream<Path> walk = Files.walk(path)) {
          walk.sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
        }
      }
    } catch (IOException ignored) {}
  }
}

