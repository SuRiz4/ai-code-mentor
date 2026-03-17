package fr.uge.aicodementor.resources;

import fr.uge.aicodementor.model.Exercise;
import fr.uge.aicodementor.repository.ExerciseRepository;
import fr.uge.aicodementor.resources.dto.ExerciseDto;
import fr.uge.aicodementor.resources.dto.TestResult;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import fr.uge.aicodementor.service.ExerciseExecutionService;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Path("/exercises")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ExerciseResource {

  private final ExerciseRepository repository;
  private final ExerciseExecutionService executionService;

  @Inject
  ExerciseResource(ExerciseRepository repository, ExerciseExecutionService executionService) {
    this.repository = Objects.requireNonNull(repository);
    this.executionService = Objects.requireNonNull(executionService);
  }

  public record SubmissionRequest(String solutionCode) {}
  public record HintRequest(String description, String studentCode, String testName, String errorMessage) {}

  @GET
  public List<ExerciseDto> list() {
    return repository.list().stream()
            .map(ExerciseDto::toDto)
            .toList();
  }

  @GET
  @Path("/{id}")
  public ExerciseDto find(@PathParam("id") long id) {
    Exercise exercise = repository.find(id);
    if (exercise == null) {
      throw new NotFoundException("Aucun exercice trouvé pour l'id " + id);
    }
    return ExerciseDto.toDto(exercise);
  }

  @GET
  @Path("/by-creator/{creatorId}")
  public List<ExerciseDto> findByCreator(@PathParam("creatorId") long creatorId) {
    return repository.findByCreator(creatorId).stream()
            .map(ExerciseDto::toDto)
            .toList();
  }

  @POST
  @Transactional
  public ExerciseDto add(ExerciseDto dto) {
    Exercise e = dto.toEntity(dto.creator());
    repository.add(e, dto.tags());
    return ExerciseDto.toDto(e);
  }

  @DELETE
  @Path("/{id}")
  @Transactional
  public void delete(@PathParam("id") long id) {
    repository.delete(id);
  }

  @POST
  @Path("/{id}/submit")
  public Response submitSolution(
          @PathParam("id") long id,
          SubmissionRequest request) {

    if (request == null || request.solutionCode() == null || request.solutionCode().isBlank()) {
      return Response.status(Response.Status.BAD_REQUEST)
              .entity(Map.of("error", "Le champ 'solutionCode' est requis."))
              .build();
    }

    try {
      TestResult result = executionService.executeSolution(id, request.solutionCode());
      return Response.ok(result).build();

    } catch (NotFoundException e) {
      return Response.status(Response.Status.NOT_FOUND)
              .entity(Map.of("error", e.getMessage()))
              .build();

    } catch (IllegalArgumentException e) {
      return Response.status(Response.Status.BAD_REQUEST)
              .entity(Map.of("error", e.getMessage()))
              .build();

    } catch (Exception e) {
      e.printStackTrace();
      return Response.serverError()
              .entity(Map.of("error", "Erreur interne du serveur."))
              .build();
    }
  }
}
