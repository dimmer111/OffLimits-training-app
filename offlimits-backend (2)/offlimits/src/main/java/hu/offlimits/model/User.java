package hu.offlimits.model;

import java.time.Instant;

public record User(long id, String username, String email, String passwordHash, String fullName,
                   boolean active, Instant createdAt, Instant lastLoginAt, Goal goal, Level level) {
    public String displayName() {
        return (fullName == null || fullName.isBlank()) ? username : fullName;
    }
}
