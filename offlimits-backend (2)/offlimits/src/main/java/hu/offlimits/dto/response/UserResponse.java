package hu.offlimits.dto.response;

import hu.offlimits.model.Admin;
import hu.offlimits.model.User;

import java.time.Instant;

/** A frontend "user" objektuma. Az id mindig String (az admin id-ja "a1"), a workouts csak az admin listában van kitöltve. */
public record UserResponse(String id, String name, String email, String role, String goal, String level,
                           String created, String lastLogin, boolean active, Integer workouts) {

    public static UserResponse of(User u, Integer workouts) {
        return new UserResponse(String.valueOf(u.id()), u.displayName(), u.email(), "user",
                u.goal().label(), u.level().label(), iso(u.createdAt()), iso(u.lastLoginAt()), u.active(), workouts);
    }

    public static UserResponse of(Admin a, Integer workouts) {
        return new UserResponse("a" + a.id(), a.displayName(), a.email(), "admin", "-", "-",
                iso(a.createdAt()), null, true, workouts);
    }

    private static String iso(Instant i) {
        return i == null ? null : i.toString();
    }
}
