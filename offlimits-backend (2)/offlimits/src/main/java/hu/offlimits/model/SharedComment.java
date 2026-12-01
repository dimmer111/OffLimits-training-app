package hu.offlimits.model;

import java.time.Instant;

public record SharedComment(long id, long planId, long userId, String userName, String text, Instant createdAt) {}
