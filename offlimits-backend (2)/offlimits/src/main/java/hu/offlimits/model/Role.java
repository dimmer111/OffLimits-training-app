package hu.offlimits.model;

public enum Role {
    USER, ADMIN;

    /** A frontend kisbetűs szerepet vár: "user" / "admin". */
    public String json() {
        return name().toLowerCase();
    }
}
