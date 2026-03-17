package fr.uge.aicodementor.model;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "tags")
public class Tag {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(unique = true, nullable = false)
  private String name;

  public Tag() {}

  public Tag(String name) {
    Objects.requireNonNull(name);
    this.name = name;
  }

  public Long getId() { return id; }
  public String getName() { return name; }
}