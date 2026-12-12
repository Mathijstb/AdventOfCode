# CLAUDE.md

## Layout

- One Maven module per year (`2015`, `2016`, `2019`, ..., `2026`), each depending on `utility`; all are listed in the root `pom.xml`.
- Day N lives in `<year>/src/main/java/dayN/DayN.java`. New days implement `aoc.Day` (`part1`/`part2` get the input lines and return the answer). Older days have a `public static void execute()` that prints the answers; leave those as they are. Every day class has `public static void main(String[] args) { Runner.run(DayN.class, args); }` so it can be run from the IDE.
- `<year>/src/main/java/Application.java` calls `Runner.run(<year>, args)`: no arguments runs the latest day, `N` runs day N, `N file` runs day N on another input, `all` runs the whole year.
- Input is `<year>/src/main/resources/inputN.csv`; accepted answers are in `<year>/src/main/resources/answers.txt` (`day<TAB>part 1<TAB>part 2`).
- `utility` has the shared code: `aoc` (Day, Runner, Letters for answers drawn as letters, Parse), `grids` (FiniteGrid, InfiniteGrid, Direction), `algorithms` (Bfs, Dijkstra, LCM, ChineseRemainder), `drawUtils` (GridDrawing to save PNGs or show a window, GifWriter for animations).
- New days and years are created by `aoc.NewDay` / `aoc.NewYear` (runnable from the IDE) or `./aoc init <year> [day]`; a new year is added to the root `pom.xml` modules, which IntelliJ imports on a Maven reload.

## Commands

- `./aoc run <year> [day] [input file]`: compile and run a day.
- `./aoc verify [year ...]`: run every committed day in its own JVM and check the accepted answers. Days listed in `known-issues.txt` may fail; anything else failing is a regression. Run it after every change to `utility`.
- `./aoc init <year> [day]`, `./aoc input <year> <day>`, `./aoc answers <year> <day>`: prepare a day, download the input, store the accepted answers (the last two need the session cookie in `~/.config/aoc/session`).
- `mvn -o test -pl utility` runs the utility unit tests.

## Puzzle input

Fetch the personal input yourself; do not ask the user to download it.

1. Open `https://adventofcode.com/<year>/day/<N>/input` in the built-in browser pane (the user is logged in there).
2. If the page says "Puzzle inputs differ by user. Please log in", ask the user to log in in the browser pane.
3. Save the input to `<year>/src/main/resources/inputN.csv`.
4. Verify the saved file against the page (line count plus a hash computed in the browser) before using it.

The browser pane cannot reach localhost, so the input has to be copied through the conversation. For large or whitespace-sensitive inputs, encode it compactly in the browser first (e.g. grid rows as hex bitmasks, sparse grids as column positions, spaces as `_`), rebuild the file locally and check the hash.

## Submitting answers

Submit answers on `https://adventofcode.com/<year>/day/<N>` (browser pane, `level` 1 or 2 form) without asking, but only when sure:

- The solution gives the expected result on every example in the puzzle text.
- The answer is confirmed by an independent check (e.g. a brute-force or second implementation).
- For part 2, the part 2 text has been read after part 1 was accepted, and the implementation matches it.

If any of these fails, do not submit; report to the user instead. After submitting, read the response and report whether it was accepted.

The last day has no part 2 puzzle: once all other stars are collected, its part 2 form is a single button with a fixed hidden answer.

## Branches and commits

Each year has its own branch `feature/<year>` (branched from `master`, merged back via PR). One commit per step, short subject, no body:

- `Advent of code <year> initial files`: module pom, `Application.java`, Day 1 skeleton, empty `input1.csv`
- `Day N init`: `DayN.java` skeleton (`./aoc init <year> <N>`), empty `inputN.csv`
- `Day N` when both parts are done in one go, otherwise `Day Na` and `Day Nb`; include the accepted answers in `answers.txt` (`./aoc answers <year> <N>`)

The puzzle text for part 2 is only visible on `https://adventofcode.com/<year>/day/<N>` after part 1 is solved.
