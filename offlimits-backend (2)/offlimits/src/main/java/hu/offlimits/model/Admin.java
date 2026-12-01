package hu.offlimits.model;

import java.time.Instant;

public record Admin(long id, String username, String email, String passwordHash, String fullName, Instant createdAt) {
    public String displayName() {
        return (fullName == null || fullName.isBlank()) ? username : fullName;
    }
}
