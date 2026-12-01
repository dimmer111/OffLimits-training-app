package hu.offlimits.model;

import java.time.Instant;

public record SharedPlan(long id, long authorId, String authorName, String title, String description, Instant createdAt) {}
