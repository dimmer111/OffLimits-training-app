package hu.offlimits.security;

import hu.offlimits.model.Role;

/** A bejelentkezett személy. Az admin külön táblából jön, ezért az azonosítója "a1", "a2"... a frontend felé. */
public record CurrentUser(Role role, long id, String email, String name) {
    public boolean admin() {
        return role == Role.ADMIN;
    }

    public String sid() {
        return (admin() ? "a" : "") + id;
    }
}
