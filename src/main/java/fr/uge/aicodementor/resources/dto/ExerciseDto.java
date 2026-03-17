package fr.uge.aicodementor.resources.dto;

import fr.uge.aicodementor.model.Exercise;
import fr.uge.aicodementor.model.Tag;
import fr.uge.aicodementor.model.Teacher;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record ExerciseDto(Long id, String difficulty, String description, String signature, String solution, String jUnit, Teacher creator, Map<String, String> hints, List<String> tags) {

  public ExerciseDto{
    hints = Map.copyOf(hints);
    tags = List.copyOf(tags);
  }

  public static ExerciseDto toDto(Exercise e) {
    return new ExerciseDto(e.getId(), e.getDifficulty(),e.getDescription(), e.getSignature(), e.getSolution(), e.getJUnit(), e.getCreator(), e.getHints(), e.getTags().stream().map(Tag::getName).collect(Collectors.toList()));
  }
  public Exercise toEntity(Teacher creator) {
    Exercise ex =  new Exercise(difficulty, description , signature, solution, jUnit, creator);
    if (hints != null) {
      ex.setHints(hints);
    }
    return ex;
  }
}

