package day25;

import fileUtils.FileReader;
import intCode.IntCode;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day25 {

    public static void main(String[] args) {
        aoc.Runner.run(Day25.class, args);
    }

    private static final String CHECKPOINT = "Security Checkpoint";
    private static final Map<String, String> BACK = Map.of("north", "south", "south", "north", "east", "west", "west", "east");

    private static long[] program;

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input25.csv");
        program = IntCode.parse(lines.get(0));
        Map<String, Room> rooms = explore();
        Room checkpoint = rooms.get(CHECKPOINT);
        List<String> items = rooms.values().stream()
                .flatMap(room -> room.items.stream())
                .filter(item -> isSafe(rooms, item))
                .toList();
        System.out.println("Safe items: " + items);

        Droid droid = new Droid();
        for (Room room : rooms.values()) {
            for (String item : room.items) {
                if (!items.contains(item)) continue;
                room.path.forEach(droid::command);
                droid.command("take " + item);
                reversed(room.path).forEach(droid::command);
            }
        }
        checkpoint.path.forEach(droid::command);
        items.forEach(item -> droid.command("drop " + item));
        String floor = checkpoint.doors.stream()
                .filter(door -> !door.equals(BACK.get(checkpoint.path.get(checkpoint.path.size() - 1))))
                .findFirst().orElseThrow();

        for (int mask = 0; mask < 1 << items.size(); mask++) {
            Droid attempt = droid.copy();
            List<String> carried = new ArrayList<>();
            for (int i = 0; i < items.size(); i++) {
                if ((mask >> i & 1) == 1) {
                    attempt.command("take " + items.get(i));
                    carried.add(items.get(i));
                }
            }
            String output = attempt.command(floor);
            Matcher password = Pattern.compile("typing (\\d+) on the keypad").matcher(output);
            if (password.find()) {
                System.out.println("Items for the pressure floor: " + carried);
                System.out.println("Part 1: password for the main airlock: " + password.group(1));
                return;
            }
        }
        throw new IllegalStateException("No combination of items opens the pressure floor");
    }

    private record Room(String name, List<String> doors, List<String> items, List<String> path) {}

    /** Breadth first search over the rooms, replaying the path from the start for every room. */
    private static Map<String, Room> explore() {
        Map<String, Room> rooms = new LinkedHashMap<>();
        Queue<List<String>> paths = new ArrayDeque<>();
        paths.add(List.of());
        Set<String> seen = new HashSet<>();
        while (!paths.isEmpty()) {
            List<String> path = paths.poll();
            Droid droid = new Droid();
            String output = droid.output;
            for (String step : path) output = droid.command(step);
            Room room = parseRoom(output, path);
            if (!seen.add(room.name)) continue;
            rooms.put(room.name, room);
            if (room.name.equals(CHECKPOINT)) continue;
            for (String door : room.doors) {
                List<String> next = new ArrayList<>(path);
                next.add(door);
                paths.add(next);
            }
        }
        return rooms;
    }

    /** An item is safe when the droid can still take it and walk away with it. */
    private static boolean isSafe(Map<String, Room> rooms, String item) {
        Room room = rooms.values().stream().filter(r -> r.items.contains(item)).findFirst().orElseThrow();
        Droid droid = new Droid();
        room.path.forEach(droid::command);
        String taken = droid.command("take " + item);
        if (droid.state != IntCode.State.WAITING || !taken.contains("You take the " + item)) return false;
        String moved = droid.command(room.doors.get(0));
        return droid.state == IntCode.State.WAITING && moved.contains("== ");
    }

    private static Room parseRoom(String output, List<String> path) {
        Matcher names = Pattern.compile("== (.+) ==").matcher(output);
        String name = null;
        while (names.find()) name = names.group(1);
        return new Room(name, section(output, "Doors here lead:"), section(output, "Items here:"), path);
    }

    private static List<String> section(String output, String header) {
        int start = output.lastIndexOf(header);
        if (start < 0) return List.of();
        return Arrays.stream(output.substring(start + header.length()).split("\n\n")[0].split("\n"))
                .filter(line -> line.startsWith("- "))
                .map(line -> line.substring(2))
                .toList();
    }

    private static List<String> reversed(List<String> path) {
        List<String> back = new ArrayList<>();
        for (int i = path.size() - 1; i >= 0; i--) back.add(BACK.get(path.get(i)));
        return back;
    }

    private static class Droid {
        private static final long STEP_LIMIT = 5_000_000;
        private final IntCode computer;
        private IntCode.State state;
        private String output;

        Droid() {
            this(new IntCode(program));
            output = command(null);
        }

        private Droid(IntCode computer) {
            this.computer = computer;
        }

        Droid copy() {
            Droid copy = new Droid(computer.copy());
            copy.state = state;
            copy.output = output;
            return copy;
        }

        String command(String command) {
            Queue<Long> input = new ArrayDeque<>();
            if (command != null) (command + "\n").chars().forEach(c -> input.add((long) c));
            StringBuilder text = new StringBuilder();
            state = computer.run(input::poll, value -> text.append((char) value), STEP_LIMIT);
            return text.toString();
        }
    }
}
