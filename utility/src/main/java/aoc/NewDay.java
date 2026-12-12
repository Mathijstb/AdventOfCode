package aoc;

import java.util.List;

/**
 * Run this class (green run icon in IntelliJ) to prepare the next day: {@code dayN/DayN.java} implementing {@link Day},
 * an {@code inputN.csv}, and the downloaded input when a session cookie is available.
 * <p>
 * Without arguments it takes the latest year and the day after its highest day. Arguments: {@code [year] [day]}.
 */
public final class NewDay {

    private NewDay() {
    }

    public static void main(String[] args) {
        Scaffold scaffold = Scaffold.forRepository();
        int year = Scaffold.argument(List.of(args), 0, scaffold.latestYear());
        int day = Scaffold.argument(List.of(args), 1, scaffold.nextDay(year));
        scaffold.createDay(year, day);
    }
}
