# Advent of Code

Java solutions per year (`2015` ... `2026`), one Maven module per year, with shared code in `utility`.

## Running

```bash
./aoc run 2026 12              # one day, checked against the accepted answers
./aoc run 2026 12 example.txt  # the same day on another input
./aoc all 2026                 # every day of a year as a table
./aoc verify                   # every committed day of every year: did anything change?
```

In IntelliJ, run a year's `Application` with the same arguments (`12`, `12 example.txt` or `all`).
Add `-Daoc.draw=true` (or `DRAW=true ./aoc run ...`) to show or save visualizations.

## A new day

```bash
./aoc init 2026 13      # day13/Day13.java implementing aoc.Day, and an empty input13.csv
./aoc input 2026 13     # download the input
./aoc answers 2026 13   # after solving: store the accepted answers for the regression check
```

`input` and `answers` need your session cookie (the `session` cookie of adventofcode.com) in
`~/.config/aoc/session` or `$AOC_SESSION`. It is never stored in the repository.

```java
public class Day13 implements Day {
    public Object part1(List<String> input) { ... }
    public Object part2(List<String> input) { ... }
}
```

## Utilities

| Package | What |
|---|---|
| `aoc` | `Day`, `Runner`, `Letters` (reads answers drawn as capital letters), `Parse` (numbers in a line) |
| `grids` | `FiniteGrid`, `InfiniteGrid`, `Grid3D`, `Direction` |
| `algorithms` | `Bfs`, `Dijkstra`, `LCM`, `ChineseRemainder` |
| `drawUtils` | `GridDrawing` (PNG or window), `GridWindow` (animation), `GifWriter`; the older `DrawGrid` still works |
| `fileUtils` | `FileReader` (used by the older days) |

## Regression check

`answers.txt` in every year holds the accepted answers. `./aoc verify` runs each day in its own JVM
(with a timeout) and compares. Days that cannot reproduce their answers for a known reason are listed in
`known-issues.txt`; any other failure is a regression.
