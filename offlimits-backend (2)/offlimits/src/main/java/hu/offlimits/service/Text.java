package hu.offlimits.service;

final class Text {
    private Text() {}

    /** trim + maximális hosszra vágás; null -> "" */
    static String clean(String s, int max) {
        if (s == null) return "";
        s = s.trim();
        return s.length() > max ? s.substring(0, max) : s;
    }
}
