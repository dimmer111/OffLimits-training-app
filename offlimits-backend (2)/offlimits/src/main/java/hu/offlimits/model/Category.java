package hu.offlimits.model;

/** A frontend izomcsoport-kategóriái; group = az exercises.muscle_group érték egyéni gyakorlatnál. */
public enum Category {
    CHEST("Chest", "chest"),
    BACK("Back", "back"),
    SHOULDERS("Shoulders", "shoulders"),
    ARMS("Arms", "biceps"),
    LEGS("Legs", "quadriceps"),
    CORE("Core", "core"),
    OTHER("Other", "full_body");

    private final String label;
    private final String group;

    Category(String label, String group) {
        this.label = label;
        this.group = group;
    }

    public String label() { return label; }
    public String group() { return group; }

    /** DB muscle_group -> kategória (pl. hamstrings -> LEGS) */
    public static Category fromGroup(String mg) {
        if (mg == null) return OTHER;
        return switch (mg) {
            case "chest" -> CHEST;
            case "back" -> BACK;
            case "shoulders" -> SHOULDERS;
            case "biceps", "triceps", "forearms" -> ARMS;
            case "quadriceps", "hamstrings", "glutes", "adductors", "calves" -> LEGS;
            case "core" -> CORE;
            default -> OTHER;
        };
    }

    public static Category fromLabel(String s) {
        for (Category c : values()) if (c.label.equals(s)) return c;
        return OTHER;
    }
}
