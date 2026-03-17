package fr.uge.aicodementor.resources.dto;

import fr.uge.aicodementor.model.Teacher;

public record TeacherDto(Long id, String firstName, String lastName) {
  public static TeacherDto toDto(Teacher t) {
    return new TeacherDto(t.getId(), t.getFirstName(), t.getLastName());
  }

  public Teacher toEntity() {
    return new Teacher(firstName, lastName);
  }
}