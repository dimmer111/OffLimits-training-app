package hu.offlimits.dto.response;

import java.util.List;

public record WorkoutLogResponse(String id, String date, String day, String name, int count, double volume,
                                 int minutes, List<LoggedExerciseResponse> ex) {}
