package day1;

import fileUtils.FileReader;
import java.util.List;

public class Day1 {

    public static void main(String[] args) {
        aoc.Runner.run(Day1.class, args);
    }

    public static void execute() {
        List<String> lists = new FileReader().readFile("input1.csv");
    }
}
