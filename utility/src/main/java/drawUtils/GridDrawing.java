package drawUtils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Draws a grid of cells (a {@code Map<Point, T>}) as an image. Every cell is a square of
 * {@link #cellSize(int)} pixels, filled with the colour from {@link #colors(Function)}; cells without a value
 * get the background colour. Painters can draw anything else (images, text) on top of a cell.
 *
 * <pre>{@code
 * GridDrawing.of(cells).colors(c -> c == '#' ? Color.DARK_GRAY : Color.WHITE).cellSize(4).save("maze.png");
 *
 * GridWindow window = GridDrawing.of(cells).colors(...).show("Sand");   // live window (or nothing when headless)
 * window.update(newCells, 20);                                           // redraw and wait 20 ms
 *
 * try (GifWriter gif = new GifWriter("sand.gif", 50)) { gif.add(drawing.render()); }
 * }</pre>
 */
public class GridDrawing<T> {

    /** Draws one cell. {@code x}/{@code y} are the pixel coordinates of the cell's top-left corner. */
    public record Cell<T>(Graphics2D g, Point point, T value, int x, int y, int size) {
        public void fill(Color color) {
            g.setColor(color);
            g.fillRect(x, y, size, size);
        }

        public void image(Image image) {
            g.drawImage(image, x, y, size, size, null);
        }

        public void text(String text, Color color) {
            g.setColor(color);
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, Math.max(6, size * 3 / 4)));
            FontMetrics m = g.getFontMetrics();
            g.drawString(text, x + (size - m.stringWidth(text)) / 2, y + (size + m.getAscent() - m.getDescent()) / 2);
        }
    }

    private Map<Point, T> cells;
    private Function<T, Color> colors = value -> Color.BLACK;
    private final Map<T, Consumer<Cell<T>>> painters = new HashMap<>();
    private Color background = Color.WHITE;
    private int cellSize = 8;
    private Rectangle bounds;

    private GridDrawing(Map<Point, T> cells) {
        this.cells = cells;
    }

    public static <T> GridDrawing<T> of(Map<Point, T> cells) {
        return new GridDrawing<>(cells);
    }

    /** One cell per character, x to the right and y down. */
    public static GridDrawing<Character> ofLines(List<String> lines) {
        Map<Point, Character> cells = new HashMap<>();
        for (int y = 0; y < lines.size(); y++)
            for (int x = 0; x < lines.get(y).length(); x++) cells.put(new Point(x, y), lines.get(y).charAt(x));
        return new GridDrawing<>(cells);
    }

    public GridDrawing<T> colors(Function<T, Color> colors) {
        this.colors = colors;
        return this;
    }

    /** Draws cells with this value with a custom painter instead of a plain colour. */
    public GridDrawing<T> painter(T value, Consumer<Cell<T>> painter) {
        painters.put(value, painter);
        return this;
    }

    public GridDrawing<T> background(Color background) {
        this.background = background;
        return this;
    }

    public GridDrawing<T> cellSize(int cellSize) {
        this.cellSize = cellSize;
        return this;
    }

    /** Fixes the drawn area (in grid coordinates), e.g. to keep the frames of an animation the same size. */
    public GridDrawing<T> bounds(Rectangle bounds) {
        this.bounds = bounds;
        return this;
    }

    public GridDrawing<T> cells(Map<Point, T> cells) {
        this.cells = cells;
        return this;
    }

    public Map<Point, T> cells() {
        return cells;
    }

    public Rectangle bounds() {
        if (bounds != null) return bounds;
        if (cells.isEmpty()) return new Rectangle(0, 0, 1, 1);
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
        for (Point p : cells.keySet()) {
            minX = Math.min(minX, p.x);
            minY = Math.min(minY, p.y);
            maxX = Math.max(maxX, p.x);
            maxY = Math.max(maxY, p.y);
        }
        return new Rectangle(minX, minY, maxX - minX + 1, maxY - minY + 1);
    }

    public BufferedImage render() {
        Rectangle area = bounds();
        BufferedImage image = new BufferedImage(area.width * cellSize, area.height * cellSize, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(background);
        g.fillRect(0, 0, image.getWidth(), image.getHeight());
        cells.forEach((p, value) -> {
            if (!area.contains(p)) return;
            Cell<T> cell = new Cell<>(g, p, value, (p.x - area.x) * cellSize, (p.y - area.y) * cellSize, cellSize);
            Consumer<Cell<T>> painter = painters.get(value);
            if (painter != null) painter.accept(cell);
            else {
                Color color = colors.apply(value);
                if (color != null) cell.fill(color);
            }
        });
        g.dispose();
        return image;
    }

    public void save(String fileName) {
        try {
            ImageIO.write(render(), "png", outputFile(fileName));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** The file to write, with its missing parent folders created. */
    static File outputFile(String fileName) throws IOException {
        File file = new File(fileName).getAbsoluteFile();
        File parent = file.getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs()) throw new IOException("Cannot create folder " + parent);
        return file;
    }

    /** Opens a window with the drawing. Without a screen (headless) the window does nothing. */
    public GridWindow<T> show(String title) {
        return new GridWindow<>(title, this);
    }
}
