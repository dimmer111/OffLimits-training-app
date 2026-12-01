package hu.offlimits.dto.request;

public record ChangePasswordRequest(String oldPassword, String newPassword) {}
