package fr.uge.aicodementor.repository;

import fr.uge.aicodementor.model.Exercise;
import fr.uge.aicodementor.model.Tag;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class ExerciseRepository {
  private final EntityManager em;

  @Inject
  ExerciseRepository(EntityManager em) {
    this.em = Objects.requireNonNull(em);
  }

  public List<Exercise> list() {
    return em.createQuery("SELECT e FROM Exercise e", Exercise.class).getResultList();
  }

  @Transactional
  public void add(Exercise exercise, List<String> tagNames) {
    if (tagNames != null && !tagNames.isEmpty()) {
      for (String tagName : tagNames) {
        Tag tag = findOrCreateTag(tagName);
        exercise.addTag(tag);
      }
    }
    em.persist(exercise);
  }
  private Tag findOrCreateTag(String name) {
    List<Tag> existing = em.createQuery("SELECT t FROM Tag t WHERE LOWER(t.name) = LOWER(:name)", Tag.class)
            .setParameter("name", name)
            .getResultList();

    if (existing.isEmpty()) {
      Tag newTag = new Tag(name);
      em.persist(newTag);
      return newTag;
    }
    return existing.getFirst();
  }

  public Exercise find(long id) {
    return em.find(Exercise.class, id);
  }

  public List<Exercise> findByCreator(long creatorId) {
    return em.createQuery("SELECT e FROM Exercise e WHERE e.creator.id = :creatorId", Exercise.class)
            .setParameter("creatorId", creatorId)
            .getResultList();
  }
  public List<String> findAllTagsNames() {
    return em.createQuery("SELECT t.name FROM Tag t", String.class).getResultList();
  }

  public void delete(long id) {
    Exercise e = em.find(Exercise.class, id);
    if (e != null) {
      em.remove(e);
    }
  }
}
