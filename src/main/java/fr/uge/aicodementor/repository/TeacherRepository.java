package fr.uge.aicodementor.repository;

import fr.uge.aicodementor.model.Teacher;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class TeacherRepository {
  private final EntityManager em;

  @Inject
  TeacherRepository(EntityManager em) {
    this.em = Objects.requireNonNull(em, "L'EntityManager ne doit pas être null");
  }

  public List<Teacher> list() {
    return em.createQuery("SELECT t FROM Teacher t", Teacher.class).getResultList();
  }

  public Teacher find(Long id) {
    return em.find(Teacher.class, id);
  }

  public void add(Teacher teacher) {
    em.persist(teacher);
  }

  public Teacher findByName(String firstName, String lastName) {
    try {
      return em.createQuery("SELECT t FROM Teacher t WHERE t.firstName = :firstName AND t.lastName = :lastName", Teacher.class)
              .setParameter("firstName", firstName)
              .setParameter("lastName", lastName)
              .getSingleResult();
    } catch (jakarta.persistence.NoResultException e) {
      return null;
    }
  }
}
