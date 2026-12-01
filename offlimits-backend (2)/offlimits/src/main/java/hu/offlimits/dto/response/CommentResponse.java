package hu.offlimits.dto.response;

public record CommentResponse(String id, String userId, String name, String text, String date) {}
