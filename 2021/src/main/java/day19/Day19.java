package day19;

import fileUtils.FileReader;

import java.util.List;

public class Day19 {

    public static void main(String[] args) {
        aoc.Runner.run(Day19.class, args);
    }

    public static void execute() {
        List<String> input = FileReader.getFileReader().readFile("input19.csv");
    }
}