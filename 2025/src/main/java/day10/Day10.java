package day10;

import fileUtils.FileReader;
import java.util.*;
import java.util.regex.Pattern;

public class Day10 {

    private record Machine(int lights, List<List<Integer>> buttons, List<Integer> joltages) {}

    private static final Pattern BUTTON = Pattern.compile("\\(([\\d,]+)\\)");

    public static void execute() {
        List<String> lines = FileReader.getFileReader().readFile("input10.csv");
        List<Machine> machines = lines.stream().filter(s -> !s.isBlank()).map(Day10::parseMachine).toList();
        System.out.println("Fewest presses for lights: " + machines.stream().mapToInt(Day10::fewestPressesForLights).sum());
    }

    private static Machine parseMachine(String line) {
        String diagram = line.substring(line.indexOf('[') + 1, line.indexOf(']'));
        int lights = 0;
        for (int i = 0; i < diagram.length(); i++) {
            if (diagram.charAt(i) == '#') lights |= 1 << i;
        }
        List<List<Integer>> buttons = BUTTON.matcher(line).results()
                .map(m -> Arrays.stream(m.group(1).split(",")).map(Integer::parseInt).toList())
                .toList();
        List<Integer> joltages = Arrays.stream(line.substring(line.indexOf('{') + 1, line.indexOf('}')).split(","))
                .map(Integer::parseInt).toList();
        return new Machine(lights, buttons, joltages);
    }

    // Pressing a button twice cancels out, so try every subset of buttons pressed once
    private static int fewestPressesForLights(Machine machine) {
        int[] masks = machine.buttons().stream().mapToInt(b -> b.stream().mapToInt(i -> 1 << i).reduce(0, (a, c) -> a | c)).toArray();
        int fewest = Integer.MAX_VALUE;
        for (int subset = 0; subset < 1 << masks.length; subset++) {
            int lights = 0;
            for (int b = 0; b < masks.length; b++) {
                if ((subset & 1 << b) != 0) lights ^= masks[b];
            }
            if (lights == machine.lights()) fewest = Math.min(fewest, Integer.bitCount(subset));
        }
        return fewest;
    }
}
