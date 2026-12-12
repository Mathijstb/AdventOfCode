package day5;

import fileUtils.FileReader;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day5 {

    public static void main(String[] args) {
        aoc.Runner.run(Day5.class, args);
    }

    private static final int MAX_DISPLAY = 9999;

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input5.csv");
        List<String> buttons = new ArrayList<>();
        Matcher matcher = Pattern.compile("\\[([^]]+)]").matcher(String.join(" ", lines));
        while (matcher.find()) buttons.add(matcher.group(1));
        System.out.println("Sum of numbers reachable in at most three presses: " + sum(reachableInPresses(buttons, 3)));
        System.out.println("Sum of numbers reachable on a four digit screen: " + sum(reachableOnScreen(buttons)));
    }

    private static Set<Long> reachableInPresses(List<String> buttons, int presses) {
        Set<Long> reached = new HashSet<>(Set.of(0L));
        Set<Long> frontier = Set.of(0L);
        for (int i = 0; i < presses; i++) {
            Set<Long> next = new HashSet<>();
            for (long value : frontier) {
                for (String button : buttons) next.add(press(value, button));
            }
            reached.addAll(next);
            frontier = next;
        }
        return reached;
    }

    // A button that would push the display past four digits does nothing, so only 0..9999 can be reached.
    private static Set<Long> reachableOnScreen(List<String> buttons) {
        Set<Long> reached = new HashSet<>(Set.of(0L));
        Deque<Long> queue = new ArrayDeque<>(List.of(0L));
        while (!queue.isEmpty()) {
            long value = queue.poll();
            for (String button : buttons) {
                long next = press(value, button);
                if (next <= MAX_DISPLAY && reached.add(next)) queue.add(next);
            }
        }
        return reached;
    }

    private static long press(long value, String button) {
        String display = Long.toString(value);
        if (button.equals("oct")) return Long.parseLong(Long.toOctalString(value));
        if (button.equals("bksp")) return display.length() <= 1 ? 0 : Long.parseLong(display.substring(0, display.length() - 1));
        if (button.startsWith("*")) return value * Long.parseLong(button.substring(1));
        if (button.startsWith("/")) return value / Long.parseLong(button.substring(1));
        if (button.contains("->")) {
            String[] parts = button.split("->");
            return Long.parseLong(display.replace(parts[0], parts[1]));
        }
        return value == 0 ? Long.parseLong(button) : Long.parseLong(display + button);
    }

    private static long sum(Set<Long> values) {
        return values.stream().mapToLong(Long::longValue).sum();
    }
}
