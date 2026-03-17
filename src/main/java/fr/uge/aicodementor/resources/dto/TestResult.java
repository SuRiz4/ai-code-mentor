package fr.uge.aicodementor.resources.dto;

import java.util.List;

public record TestResult(
        long found,
        long succeeded,
        long failed,
        List<TestFailure> failures
) {
  public TestResult{
    failures = List.copyOf(failures);
  }
  public record TestFailure(String testName, String message, String hint) {}
}