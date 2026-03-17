package fr.uge.aicodementor.resources.dto;

import fr.uge.aicodementor.model.Student;

public record StudentDto(Long id, String firstName, String lastName) {
  public static StudentDto toDto(Student s) {
    return new StudentDto(s.getId(), s.getFirstName(), s.getLastName());
  }

  public Student toEntity() {
    return new Student(firstName, lastName);
  }
}