package fr.uge.aicodementor.resources;

import fr.uge.aicodementor.model.Student;
import fr.uge.aicodementor.repository.StudentRepository;
import fr.uge.aicodementor.resources.dto.StudentDto;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.List;
import java.util.Objects;

@Path("/students")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class StudentResource {

  private final StudentRepository repository;

  @Inject
  StudentResource(StudentRepository repository){
    this.repository = Objects.requireNonNull(repository);
  }

  @GET
  public List<StudentDto> list() {
    return repository.list().stream()
            .map(StudentDto::toDto)
            .toList();
  }

  @POST
  @Transactional
  public StudentDto add(StudentDto dto) {
    Student s = dto.toEntity();
    repository.add(s);
    return StudentDto.toDto(s);
  }

  @GET
  @Path("/{id}")
  public StudentDto find(@PathParam("id") long id) {
    Student s = repository.find(id);
    if (s == null) {
      throw new NotFoundException("Aucun enseignant trouvé pour l'id " + id);
    }
    return StudentDto.toDto(s);
  }

  @GET
  @Path("/search")
  public StudentDto search(@QueryParam("firstName") String firstName,
                           @QueryParam("lastName") String lastName) {
    if (firstName == null || lastName == null) {
      throw new WebApplicationException("Les paramètres firstName et lastName sont obligatoires", 400);
    }
    Student s = repository.findByName(firstName, lastName);
    if (s == null) {
      throw new WebApplicationException(jakarta.ws.rs.core.Response.Status.NO_CONTENT);
    }
    return StudentDto.toDto(s);
  }
}