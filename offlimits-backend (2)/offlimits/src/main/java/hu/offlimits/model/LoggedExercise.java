package hu.offlimits.model;

public record LoggedExercise(long logId, String name, String muscleGroup, int sets, int reps, double weight) {}
