package fr.uge.aicodementor.service;

import de.kherud.llama.*;
import fr.uge.aicodementor.resources.TeacherResource;
import io.quarkus.runtime.Startup;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@ApplicationScoped
@Startup
public final class LlmService {
  private final LlamaModel model;

  @Inject
  public LlmService() {
    try {
      ModelParameters modelParams = new ModelParameters()
              .setModelUrl("https://huggingface.co/Qwen/Qwen2.5-Coder-7B-Instruct-GGUF/resolve/main/qwen2.5-coder-7b-instruct-q4_k_m.gguf")
              .setCtxSize(16384).setParallel(4).setGpuLayers(37);
      this.model = new LlamaModel(modelParams);
    } catch (Exception e) {
      throw new RuntimeException("Impossible de charger le modèle LLM", e);
    }
  }

  public String fixCode(String codeType, String currentCode, String contextCode, String errorMessage) {
    String systemPrompt = getFixCodeSystemPrompt(codeType, errorMessage);
    String userPrompt = String.format("""
          CONTEXTE
          %s
          
          CODE À CORRIGER
          %s
          
          ERREURS À RÉSOUDRE
          %s
          """, contextCode, currentCode, errorMessage);

    return cleanLlmOutput(callLlm(systemPrompt, userPrompt), "java");
  }

  public String smartFix(String solutionCode, String testCode, String errorMessage) {
    String systemPrompt = getSmartFixSystemPrompt();
    String userPrompt = String.format("""
          === SOLUTION ===
          %s
          
          === TESTS ===
          %s
          
          === ERREUR JUNIT ===
          %s
          """, solutionCode, testCode, errorMessage);

    return cleanLlmOutput(callLlm(systemPrompt, userPrompt), "json");
  }

  public Multi<String> streamExerciseJson(TeacherResource.GenerateExerciseRequest prompt, List<String> existingTags) {
    String systemPrompt = getExerciseSystemPrompt(existingTags);
    String formatted = formatChatML(systemPrompt, "Génère un exercice sur : " + prompt.prompt());

    InferenceParameters params = new InferenceParameters(formatted)
            .setTemperature(0.2f)
            .setStopStrings("<|im_end|>")
            .setNPredict(2048);

    return Multi.createFrom().iterable(model.generate(params))
            .map(LlamaOutput::toString)
            .runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
  }

  public String generateTestsAndHints(String exerciseJson) {
    return cleanLlmOutput(callLlm(getGenerateTestsSystemPrompt(), exerciseJson), "json");
  }

  public String callLlm(String systemPrompt, String userPrompt) {
    String formatted = formatChatML(systemPrompt, userPrompt);
    InferenceParameters params = new InferenceParameters(formatted)
            .setTemperature(0.2f).setStopStrings("<|im_end|>");

    StringBuilder sb = new StringBuilder();
    for (LlamaOutput output : model.generate(params)) {
      sb.append(output);
    }

    String res = sb.toString().trim();
    if (res.endsWith("<|im_end|>")) {
      res = res.substring(0, res.length() - 10);
    }
    return res.trim();
  }

  public String cleanLlmOutput(String llmResponse, String expectedType) {
    if (llmResponse == null || llmResponse.trim().isEmpty()) return "";

    String regex = String.format("(?is)```\\s*(" + Pattern.quote(expectedType) + ")?\\s*(.*?)\\s*```");
    Matcher matcher = Pattern.compile(regex).matcher(llmResponse);
    if (matcher.find()) return matcher.group(2).trim();

    if ("json".equalsIgnoreCase(expectedType)) {
      int start = llmResponse.indexOf('{');
      int end = llmResponse.lastIndexOf('}');
      if (start != -1 && end != -1 && end > start) {
        return llmResponse.substring(start, end + 1).trim();
      }
    }
    return llmResponse.trim();
  }

  private String getFixCodeSystemPrompt(String codeType, String errorMessage) {
    if ("SOLUTION_FROM_TESTS".equals(codeType)) {
      return """
          Tu es un expert Java.
          CONTEXTE : Une 'Solution' a été écrite, mais elle échoue les tests unitaires fournis.
          TACHE : Modifie le code de la 'Solution' pour qu'il gère les cas limites imposés par les tests (null, vide, etc.).
          RÈGLES :
          1. Ne touche PAS aux tests.
          2. Analyse l'erreur (Stacktrace ou Assertion). Si c'est un NullPointerException, ajoute un check de nullité.
          3. Réponds UNIQUEMENT avec le code Java corrigé de la classe Solution.""";
    } else if ("JUNIT".equals(codeType) && !errorMessage.contains("COMPILATION_ERROR")) {
      return """
            Tu es un expert Java JUnit.
            CONTEXTE : La 'Solution' fournie est la vérité terrain. Elle fonctionne.
            PROBLEME : Les tests échouent car les assertions (expected) ne correspondent pas au résultat réel de la solution.
            TACHE : Corrige uniquement les valeurs 'expected' dans les assertions pour qu'elles matchent les erreurs reportées.
            RÈGLES :
            1. Ne change PAS la logique des tests.
            2. Ne change PAS la Solution.
            3. Réponds seulement avec le code Java de la classe de test corrigée.
            4. Si la Solution lève une exception, utilise assertThrows.""";
    }
    return """
            Tu es un expert Java.
            Le code fourni contient des erreurs de compilation.
            TACHE : Corrige le code pour qu'il compile parfaitement.
            RÈGLES :
            1. Ne change pas les signatures de méthodes imposées.
            2. Réponds SEULEMENT avec le code Java corrigé.
            """;
  }

  private String getSmartFixSystemPrompt() {
    return """
          Tu es un expert Java senior.
          CONTEXTE : Tu as une classe 'Solution' et une classe 'SolutionTest'. L'exécution des tests échoue.
          ANALYSE :
          1. Regarde le message d'erreur.
          2. Détermine qui est en tort :
             - CAS A (Test Faux) : Le test attend une valeur (ex: 5) mais la logique de la solution produit autre chose (ex: 4) qui semble correct. -> CORRIGE LE TEST.
             - CAS B (Solution Buggée) : La solution plante (Exception) ou sa logique est visiblement fausse par rapport à l'énoncé implicite. -> CORRIGE LA SOLUTION.
          
          SORTIE ATTENDUE (JSON STRICT) :
          {
              "target": "SOLUTION" ou "JUNIT",
              "fixedCode": "Le code complet corrigé de la classe ciblée"
          }
          """;
  }

  private String getExerciseSystemPrompt(List<String> tags) {
    String tagsContext = (tags == null || tags.isEmpty())
            ? ""
            : "Tags existants (à privilégier) : " + String.join(", ", tags) + ".";

    return String.format("""
          Tu es un assistant expert qui génère des exercices Java au format JSON.
          Réponds UNIQUEMENT avec le JSON brut. Pas de markdown, pas d'intro.
          Format attendu: {"difficulty": "...", "description": "...", "signature": "...", "solution": "...", "tags": ["...", "..."]}
          'difficulty' est une des difficulté suivante: L1, L2, L3, M1, ou M2.
           La 'solution' doit être une classe avec comme nom 'Solution', Inclus TOUJOURS les imports nécessaires en haut du fichier, ne cree pas de main pour la solution seulement la ou les methodes,.
           IMPORTANT : la 'signature' de la méthode doit AUSSI être présentée à l'intérieur d'une Classe nommée 'Solution' (ex: "public class Solution { public int maMethode(...) }").
           'tags' : Choisis 1 à 3 tags pertinents. %s , tu peux en inventer d'autres si tu a besoin d'autre tags qui ne sont pas encore présent.
          
          %s
          """, tagsContext, getRobustnessExample());
  }

  private String getRobustnessExample() {
    return """
          EXEMPLE DE CODE ET SIGNATURE ROBUSTE ATTENDU :
          la signature :
          public class Solution { public static int sumOfEvenNumbers(List<Integer> numbers); }
          
          la solution :
          import java.util.List;
          import java.util.Objects;
          
          public class Solution {
              public static int sumOfEvenNumbers(List<Integer> numbers) {
                  if (numbers == null || numbers.isEmpty()) return 0;
                  return numbers.stream()
                                .filter(Objects::nonNull)
                                .filter(n -> n % 2 == 0)
                                .mapToInt(Integer::intValue)
                                .sum();
              }
          }
          """;
  }

  private String formatChatML(String system, String user) {
    return String.format("<|im_start|>system\n%s<|im_end|>\n<|im_start|>user\n%s<|im_end|>\n<|im_start|>assistant\n", system, user);
  }

  private String getGenerateTestsSystemPrompt() {
    return """ 
          Tu es un expert QA Java. Tu dois générer les tests JUnit 5 ET les indices pédagogiques associés.  Réponds UNIQUEMENT avec un JSON suivant cette structure exacte :
          {
            "jUnit": "Le code complet de la classe SolutionTest...",
            "hints": {
              "testMethodName1": "Indice pour l'étudiant si ce test échoue...",
              "testMethodName2": "Autre indice..."
            }
          }
          Les clés de 'hints' DOIVENT correspondre EXACTEMENT aux noms des méthodes @Test générées.
          Les indices ne doivent pas donner la solution, mais guider (ex: "Attention aux cas limites avec null").
          RÈGLES STRICTES POUR LE CHAMPS DU JSON CONSACRE AU Junit :
          La classe Junit générer dans le champs associé doit être une classe Junit 5 complete
                  1.  Remplis le champs Junit SEULEMENT avec le code Java brut de la classe de test. N'inclus AUCUN autre texte, explication, ou ```java.
                  2.  LOGIQUE D'APPEL :Analyse la signature de la méthode dans la 'solution'.
                      Méthodes Statiques :Si la méthode est `static`, appelle-la directement par son nom de classe (ex: `Solution.maMethode(...)`). N'instancie JAMAIS la classe `Solution`.
                      Méthodes d'Instance :Si la méthode n'est PAS `static`, crée une instance (ex: `Solution solver = new Solution();`) et utilise cette instance pour l'appel (Si la classe n'a pas comme nom Solution, utilise le nom que tu vois).
                  3.  NOMMAGE : Nomme la classe de test `SolutionTest` (si la classe est `Solution`).
                  4.  ROBUSTE : Utilise la 'description' du JSON pour créer des cas de test nominaux et des cas limites pertinents.
                      IMPORTS REQUIS : Inclus TOUJOURS les imports nécessaires en haut du fichier
                  Evite de placer tout tes assertequals sous une seul methode @Test, cree en plusieurs en fonction des differents scénarios que tu tente de verifier.""";
  }
}