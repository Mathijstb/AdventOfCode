package aoc;

import java.util.List;

/**
 * One Advent of Code puzzle. The runner creates a new instance per run and calls {@link #part1} and then
 * {@link #part2} with the same input, so work shared by both parts can be kept in a field.
 * <p>
 * Return the answer as it is submitted on the website (a number, or a String for text answers).
 */
public interface Day {

    Object part1(List<String> input);

    /** The last day of an event has no second puzzle; leave this unimplemented there. */
    default Object part2(List<String> input) {
        return null;
    }
}
