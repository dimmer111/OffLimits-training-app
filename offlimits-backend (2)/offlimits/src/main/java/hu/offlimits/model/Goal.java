package hu.offlimits.model;

public enum Goal {
    STRENGTH("strength", "Build strength"),
    MUSCLE_GAIN("muscle_gain", "Build muscle"),
    ENDURANCE("endurance", "Endurance");

    private final String code;
    private final String label;

    Goal(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String code() { return code; }
    public String label() { return label; }

    public static Goal fromCode(String c) {
        for (Goal g : values()) if (g.code.equals(c)) return g;
        return STRENGTH;
    }

    public static Goal fromLabel(String s) {
        for (Goal g : values()) if (g.label.equals(s)) return g;
        return STRENGTH;
    }
}
