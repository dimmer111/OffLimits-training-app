package hu.offlimits.model;

/** Egy gyakorlat a heti tervben (workout_plan_exercises + exercises). */
public record PlanExercise(long id, long exerciseId, String name, String muscleGroup, WeekDay day,
                           int sets, int reps, double weight) {}
