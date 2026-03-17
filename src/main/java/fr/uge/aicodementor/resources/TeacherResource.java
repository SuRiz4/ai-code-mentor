package fr.uge.aicodementor.resources;
import fr.uge.aicodementor.repository.ExerciseRepository;
import fr.uge.aicodementor.service.CodeCompiler;
import fr.uge.aicodementor.service.LlmService;

import fr.uge.aicodementor.model.Teacher;
import fr.uge.aicodementor.repository.TeacherRepository;
import fr.uge.aicodementor.resources.dto.TeacherDto;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Path("/teachers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TeacherResource {
  private final TeacherRepository repository;
  private final ExerciseRepository exerciseRepository;
  private final CodeCompiler codeCompiler;
  private final LlmService llmService;

  @Inject
  TeacherResource(
          TeacherRepository repository,
          ExerciseRepository exerciseRepository,
          CodeCompiler codeCompiler,
          LlmService llmService){
    this.repository = Objects.requireNonNull(repository);
    this.exerciseRepository = Objects.requireNonNull(exerciseRepository);
    this.codeCompiler = Objects.requireNonNull(codeCompiler);
    this.llmService = Objects.requireNonNull(llmService);
  }

  public record SmartFixReq(String solution, String jUnit, String errorMessage) {}
  public record ValidateSolReq(String solution) {}
  public record ValidateFullReq(String solution, String jUnit, Map<String, String> hints) {
    public ValidateFullReq{
      hints = Map.copyOf(hints);
    }
  }
  public record FixRequest(String codeType, String currentCode, String contextCode, String errorMessage) {}

  @POST @Path("/verify-solution")
  public Response verifySolution(ValidateSolReq req) {
    return Response.ok(codeCompiler.checkSolutionCompilation(req.solution())).build();
  }

  @POST @Path("/verify-full")
  public Response verifyFull(ValidateFullReq req) {
    return Response.ok(codeCompiler.validateFullExercise(req.solution(), req.jUnit(), req.hints() )).build();
  }

  @POST @Path("/fix-code")
  public Response fixCode(FixRequest req) {
    try {
      String fixed = llmService.fixCode(req.codeType(), req.currentCode(), req.contextCode(), req.errorMessage());
      return Response.ok(fixed).build();
    } catch (Exception e) {
      return Response.serverError().entity(e.getMessage()).build();
    }
  }
  @POST @Path("/smart-fix")
  public Response smartFix(SmartFixReq req) {
    try {
      String resultJson = llmService.smartFix(req.solution(), req.jUnit(), req.errorMessage());
      return Response.ok(resultJson).build();
    } catch (Exception e) {
      return Response.serverError().entity(e.getMessage()).build();
    }
  }


  public record GenerateExerciseRequest(String prompt) {}

  @GET
  public List<TeacherDto> list() {
    return repository.list().stream()
            .map(TeacherDto::toDto)
            .toList();
  }

  @POST
  @Transactional
  public TeacherDto add(TeacherDto dto) {
    Teacher t = dto.toEntity();
    repository.add(t);
    return TeacherDto.toDto(t);
  }

  @GET
  @Path("/{id}")
  public TeacherDto find(@PathParam("id") long id) {
    Teacher t = repository.find(id);
    if (t == null) {
      throw new NotFoundException("Aucun enseignant trouvé pour l'id " + id);
    }
    return TeacherDto.toDto(t);
  }

  @POST
  @Path("/stream/exercise")
  @Produces(MediaType.TEXT_PLAIN)
  @Consumes(MediaType.APPLICATION_JSON)
  public Multi<String> streamExercise(GenerateExerciseRequest prompt) {
    return Uni.createFrom().item(exerciseRepository::findAllTagsNames)
            .runSubscriptionOn(Infrastructure.getDefaultWorkerPool())
            .onItem().transformToMulti(tags -> llmService.streamExerciseJson(prompt, tags));
  }

  @POST
  @Path("/generate-tests")
  public Response generateTestsOnly(String jsonExercise) {
    try {
      String junitTestCode = llmService.generateTestsAndHints(jsonExercise);
      return Response.ok(junitTestCode/*verifiedCode*/).type(MediaType.APPLICATION_JSON).build();
    } catch (Exception e) {
      return Response.serverError().entity(e.getMessage()).build();
    }
  }

  @GET
  @Path("/search")
  public TeacherDto search(@QueryParam("firstName") String firstName,
                           @QueryParam("lastName") String lastName) {
    if (firstName == null || lastName == null) {
      throw new WebApplicationException("Les paramètres firstName et lastName sont obligatoires", 400);
    }
    Teacher t = repository.findByName(firstName, lastName);
    if (t == null) {
      throw new WebApplicationException(jakarta.ws.rs.core.Response.Status.NO_CONTENT);
    }
    return TeacherDto.toDto(t);
  }
}