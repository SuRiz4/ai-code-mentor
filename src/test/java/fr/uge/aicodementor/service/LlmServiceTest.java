package fr.uge.aicodementor.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.uge.aicodementor.resources.TeacherResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

@QuarkusTest
public class LlmServiceTest {

  private final LlmService llmService;

  private final CodeCompiler codeCompiler;

  @Inject
  LlmServiceTest(LlmService llmService, CodeCompiler codeCompiler) {
    this.llmService = llmService;
    this.codeCompiler = codeCompiler;
  }

  private final ObjectMapper mapper = new ObjectMapper();

  @Test
  public void testFixCode_ShouldProduceCompilableJava() {
    String brokenCode = "public class Solution { public int add(int a, int b) { return a + b } }";
    String errorMsg = "error: ';' expected";

    String fixedCode = llmService.fixCode("GENERAL", brokenCode, "", errorMsg);

    Assertions.assertNotNull(fixedCode);
    Assertions.assertFalse(fixedCode.isEmpty());

    CodeCompiler.ValidationReport report = codeCompiler.checkSolutionCompilation(fixedCode);

    Assertions.assertTrue(report.success(),
            "L'IA a généré un code invalide ! Erreur compilateur : " + report.message());
  }

  @Test
  public void testSmartFix_ShouldReturnValidJson() throws Exception {
    String solution = "public class Solution { public int zero() { return 0; } }";
    String test = "assertEquals(1, new Solution().zero());";
    String error = "expected: <1> but was: <0>";

    String jsonResult = llmService.smartFix(solution, test, error);
    JsonNode node = mapper.readTree(jsonResult);

    Assertions.assertTrue(node.has("target"), "JSON doit contenir 'target'");
    Assertions.assertTrue(node.has("fixedCode"), "JSON doit contenir 'fixedCode'");
  }

  @Test
  public void testStreamExerciseJson_ShouldGenerateValidJsonExercise() throws Exception {
    TeacherResource.GenerateExerciseRequest request =
            new TeacherResource.GenerateExerciseRequest("Exercice simple sur les entiers");
    List<String> tags = List.of("MATH");

    String fullJson = llmService.streamExerciseJson(request, tags)
            .collect().with(Collectors.joining(""))
            .await().atMost(Duration.ofMinutes(5));

    System.out.println("JSON Généré par le stream : " + fullJson);
    String fullJsonClean = llmService.cleanLlmOutput(fullJson,"json");
    JsonNode node = mapper.readTree(fullJsonClean);

    Assertions.assertTrue(node.has("difficulty"), "Manque le champ 'difficulty'");
    Assertions.assertTrue(node.has("description"), "Manque le champ 'description'");
    Assertions.assertTrue(node.has("signature"), "Manque le champ 'signature'");
    Assertions.assertTrue(node.has("solution"), "Manque le champ 'solution'");
    Assertions.assertTrue(node.has("tags"), "Manque le champ 'tags'");

    Assertions.assertTrue(node.get("tags").isArray(), "'tags' doit être un tableau JSON");
  }

  @Test
  public void testGenerateTestsAndHints_ShouldGenerateTests() throws Exception {
    String exerciseJson = """
                {
                    "difficulty": "L1",
                    "description": "Retourne true.",
                    "signature": "public boolean isTrue()",
                    "solution": "public class Solution { public boolean isTrue() { return true; } }"
                }
                """;

    String result = llmService.generateTestsAndHints(exerciseJson);

    JsonNode node = mapper.readTree(result);

    Assertions.assertTrue(node.has("jUnit"), "Manque le champ 'jUnit'");
    Assertions.assertTrue(node.has("hints"), "Manque le champ 'hints'");

    String junitCode = node.get("jUnit").asText();
    Assertions.assertTrue(junitCode.contains("class SolutionTest"), "Le code JUnit semble invalide " + junitCode);
  }
}