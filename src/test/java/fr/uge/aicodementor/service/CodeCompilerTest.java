package fr.uge.aicodementor.service;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class CodeCompilerTest {

  private final CodeCompiler compiler;
  @Inject
  CodeCompilerTest(CodeCompiler codeCompiler) {
    this.compiler = codeCompiler;
  }

  @Test
  void checkSolutionCompilation_ShouldSucceed_WhenCodeIsValid() {
    String validCode = "public class Solution { public int add(int a, int b) { return a + b; } }";

    CodeCompiler.ValidationReport report = compiler.checkSolutionCompilation(validCode);

    assertTrue(report.success(), "La compilation devrait réussir");
    assertEquals("OK", report.errorType());
    assertNull(report.testResult());
  }

  @Test
  void checkSolutionCompilation_ShouldFail_WhenSyntaxIsInvalid() {
    String invalidCode = "public class Solution { ce code ne veut rien dire }";

    CodeCompiler.ValidationReport report = compiler.checkSolutionCompilation(invalidCode);

    assertFalse(report.success(), "La compilation devrait échouer");
    assertEquals("COMPILATION_ERROR", report.errorType());
    assertNotNull(report.message());
    assertFalse(report.message().isEmpty());
  }

  @Test
  void validateCodeSecurity_ShouldThrow_WhenSystemExitIsUsed() {
    String maliciousCode = "public class Solution { void kill() { System.exit(0); } }";

    Exception exception = assertThrows(SecurityException.class, () -> {
      compiler.validateFullExercise(maliciousCode, "", Collections.emptyMap());
    });

    assertEquals("Code interdit détecté.", exception.getMessage());
  }

  @Test
  void validateFullExercise_ShouldRunTests_WhenCompilationSucceeds() {
    String solution = "public class Solution { public boolean isTrue() { return true; } }";
    String test = """
                import org.junit.jupiter.api.Test;
                import static org.junit.jupiter.api.Assertions.assertTrue;
                public class SolutionTest {
                    @Test
                    void testTrue() {
                        assertTrue(new Solution().isTrue());
                    }
                }
                """;

    CodeCompiler.ValidationReport report = compiler.validateFullExercise(solution, test, Collections.emptyMap());

    assertTrue(report.success());
    assertEquals("SUCCESS", report.errorType());
    assertNotNull(report.testResult());
    assertEquals(0, report.testResult().failed());
  }
}