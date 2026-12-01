package hu.offlimits.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

public enum WeekDay {
    MONDAY("Monday"), TUESDAY("Tuesday"), WEDNESDAY("Wednesday"), THURSDAY("Thursday"),
    FRIDAY("Friday"), SATURDAY("Saturday"), SUNDAY("Sunday");

    private final String label;

    WeekDay(String label) {
        this.label = label;
    }

    public String label() { return label; }

    /** 1 = hétfő ... 7 = vasárnap (ez van az adatbázisban) */
    public int value() { return ordinal() + 1; }

    /** @return null, ha ismeretlen */
    public static WeekDay fromLabel(String s) {
        for (WeekDay d : values()) if (d.label.equals(s)) return d;
        return null;
    }

    /** @return null, ha 1..7-en kívüli */
    public static WeekDay fromValue(int v) {
        return (v >= 1 && v <= 7) ? values()[v - 1] : null;
    }

    public static WeekDay of(Instant i) {
        return values()[LocalDate.ofInstant(i, ZoneOffset.UTC).getDayOfWeek().getValue() - 1];
    }
}
