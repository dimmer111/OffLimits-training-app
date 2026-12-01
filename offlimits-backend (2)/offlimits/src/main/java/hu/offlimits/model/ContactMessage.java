package hu.offlimits.model;

import java.time.Instant;

public record ContactMessage(long id, String name, String email, String subject, String text, boolean read, Instant createdAt) {}
