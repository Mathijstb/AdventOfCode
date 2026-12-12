package aoc;

import java.time.Year;
import java.util.List;
import java.util.Scanner;

/**
 * Run this class (green run icon in IntelliJ) to create a new year module with day 1. It asks which year, suggesting
 * the current year when that module does not exist yet, otherwise the year after the latest. Argument: {@code [year]}.
 */
public final class NewYear {

    private NewYear() {
    }

    public static void main(String[] args) {
        Scaffold scaffold = Scaffold.forRepository();
        int current = Year.now().getValue();
        int suggestion = scaffold.yearExists(current) ? scaffold.latestYear() + 1 : current;
        int year = args.length > 0 ? Scaffold.argument(List.of(args), 0, suggestion) : ask(suggestion);
        scaffold.createYear(year);
        scaffold.createDay(year, 1);
    }

    private static int ask(int suggestion) {
        System.out.print("Year to create [" + suggestion + "]: ");
        System.out.flush();
        Scanner in = new Scanner(System.in);
        String answer = in.hasNextLine() ? in.nextLine().trim() : "";
        return answer.isEmpty() ? suggestion : Integer.parseInt(answer);
    }
}
