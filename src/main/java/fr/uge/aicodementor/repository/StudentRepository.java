package fr.uge.aicodementor.repository;

import fr.uge.aicodementor.model.Student;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class StudentRepository {
  private final EntityManager em;

  @Inject
  StudentRepository(EntityManager em) {
    this.em = Objects.requireNonNull(em);
  }

  public List<Student> list() {
    return em.createQuery("SELECT t FROM Student t", Student.class).getResultList();
  }

  public Student find(Long id) {
    return em.find(Student.class, id);
  }

  public void add(Student student) {
    em.persist(student);
  }

  public Student findByName(String firstName, String lastName) {
    try {
      return em.createQuery("SELECT t FROM Student t WHERE t.firstName = :firstName AND t.lastName = :lastName", Student.class)
              .setParameter("firstName", firstName)
              .setParameter("lastName", lastName)
              .getSingleResult();
    } catch (jakarta.persistence.NoResultException e) {
      return null;
    }
  }
}

