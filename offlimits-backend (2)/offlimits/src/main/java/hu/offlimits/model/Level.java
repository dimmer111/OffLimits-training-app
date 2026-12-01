package hu.offlimits.model;

/** Edzettségi szint (user_fitness.fitness_level) és gyakorlat nehézsége (exercises.difficulty). */
public enum Level {
    BEGINNER("beginner", "Beginner"),
    INTERMEDIATE("intermediate", "Intermediate"),
    ADVANCED("advanced", "Advanced");

    private final String code;
    private final String label;

    Level(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String code() { return code; }
    public String label() { return label; }

    public static Level fromCode(String c) {
        for (Level l : values()) if (l.code.equals(c)) return l;
        return BEGINNER;
    }

    public static Level fromLabel(String s) {
        for (Level l : values()) if (l.label.equals(s)) return l;
        return BEGINNER;
    }
}
