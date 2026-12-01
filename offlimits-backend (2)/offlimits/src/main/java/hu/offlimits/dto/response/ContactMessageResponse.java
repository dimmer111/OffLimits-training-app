package hu.offlimits.dto.response;

public record ContactMessageResponse(String id, String name, String email, String subject, String text,
                                     boolean read, String date) {}
