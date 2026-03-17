package fr.uge.aicodementor.model;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "teachers")
public class Teacher {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String firstName;
  private String lastName;

  public Teacher() {}

  public Teacher(String firstName, String lastName) {
    Objects.requireNonNull(firstName);
    Objects.requireNonNull(lastName);
    this.firstName = firstName;
    this.lastName = lastName;
  }

  public Long getId() { return id; }
  public String getFirstName() { return firstName; }
  public String getLastName() { return lastName; }
}