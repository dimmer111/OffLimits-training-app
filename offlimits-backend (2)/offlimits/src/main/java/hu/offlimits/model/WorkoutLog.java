package hu.offlimits.model;

import java.time.Instant;

/** day = null, ha a régi sorban nincs napja. */
public record WorkoutLog(long id, WeekDay day, Instant when, Integer durationSeconds) {}
