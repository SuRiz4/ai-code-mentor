package fr.uge.aicodementor.model;

import jakarta.persistence.*;

import java.util.*;

@Entity
@Table(name = "exercises")
public class Exercise {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String difficulty;
  @Lob
  private String description;
  @Lob
  private String signature;
  @Lob
  private String solution;
  @Lob
  private String jUnit;

  @ManyToOne
  @JoinColumn(name = "creator_id")
  private Teacher creator;

  @ElementCollection
  @CollectionTable(name = "exercise_hints", joinColumns = @JoinColumn(name = "exercise_id"))
  @MapKeyColumn(name = "test_method_name")
  @Column(name = "hint_text", length = 1000)
  private Map<String, String> hints = new HashMap<>();

  @ManyToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
  @JoinTable(
          name = "exercise_tags",
          joinColumns = @JoinColumn(name = "exercise_id"),
          inverseJoinColumns = @JoinColumn(name = "tag_id")
  )
  private Set<Tag> tags = new HashSet<>();

  public Exercise() {}

  public Exercise(String difficulty, String description, String signature, String solution, String jUnit, Teacher creator) {
    Objects.requireNonNull(description);
    Objects.requireNonNull(difficulty);
    Objects.requireNonNull(signature);
    Objects.requireNonNull(solution);
    Objects.requireNonNull(jUnit);
    Objects.requireNonNull(creator);
    this.difficulty = difficulty;
    this.creator = creator;
    this.description = description;
    this.signature = signature;
    this.solution = solution;
    this.jUnit = jUnit;
  }

  public Long getId() { return id; }
  public String getDifficulty() { return difficulty; }
  public Teacher getCreator() { return creator; }
  public String getDescription() {
    return description;
  }
  public String getSignature() { return signature; }
  public String getSolution() { return solution; }
  public String getJUnit() { return jUnit; }
  public Map<String, String> getHints() { return Map.copyOf(hints); }
  public void setHints(Map<String, String> hints) { this.hints = Map.copyOf(hints); }
  public Set<Tag> getTags() { return Set.copyOf(tags); }
  public void setTags(Set<Tag> tags) { this.tags = Set.copyOf(tags); }
  public void addTag(Tag tag) {
    this.tags.add(tag);
  }
}
