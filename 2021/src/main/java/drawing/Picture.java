package drawing;

import aoc.Runner;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

/**
 * The drawings of 2021: every day saves one picture of its answer to {@code images/2021/dayN.png}, with a header
 * naming the puzzle, one sentence that states the problem that was solved, a legend of the drawing and the answers. Only saved when drawing is enabled
 * ({@code DRAW=true ./aoc run 2021 N}).
 */
public final class Picture {

    public static final Color NIGHT = new Color(15, 15, 35);
    public static final Color GOLD = new Color(255, 255, 102);
    public static final Color GREEN = new Color(0, 204, 0);
    public static final Color SILVER = new Color(153, 153, 204);
    public static final Color TEXT = new Color(204, 204, 204);

    private static final int MIN_WIDTH = 720;
    private static final int MAX_WIDTH = 1600;
    private static final int MARGIN = 16;

    private Picture() {
    }

    /** A blank image in the night colour, with antialiasing on, to draw on. */
    public static BufferedImage canvas(int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = graphics(image);
        g.setColor(NIGHT);
        g.fillRect(0, 0, width, height);
        g.dispose();
        return image;
    }

    public static Graphics2D graphics(BufferedImage image) {
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g;
    }

    public static void dot(Graphics2D g, double x, double y, double r, Color color) {
        g.setColor(color);
        g.fill(new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
    }

    public static void line(Graphics2D g, double x1, double y1, double x2, double y2, Color color, float width) {
        g.setColor(color);
        g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(x1, y1, x2, y2));
    }

    public static void text(Graphics2D g, String text, double x, double y, int size, Color color) {
        g.setColor(color);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, size));
        g.drawString(text, (float) x, (float) y);
    }

    public static void centeredText(Graphics2D g, String text, double x, double y, int size, Color color) {
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, size));
        FontMetrics m = g.getFontMetrics();
        g.setColor(color);
        g.drawString(text, (float) (x - m.stringWidth(text) / 2.0), (float) (y + (m.getAscent() - m.getDescent()) / 2.0));
    }

    /** A colour on a cold-to-warm scale for a fraction 0..1. */
    public static Color heat(double fraction) {
        float f = (float) Math.max(0, Math.min(1, fraction));
        return Color.getHSBColor(0.66f - 0.66f * f, 0.85f, 0.95f);
    }

    public static Color alpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    /**
     * Saves the picture of a day with a header: the title, the problem in one sentence, the legend of the drawing and
     * the answers. Wide images are scaled down, narrow ones scaled up (pixel art stays sharp).
     */
    public static void save(int day, String title, String problem, String legend, BufferedImage image, Object... answers) {
        if (!Runner.drawingEnabled()) return;
        BufferedImage body = scaled(image);
        int width = body.getWidth();
        BufferedImage probe = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        Graphics2D pg = graphics(probe);
        Font titleFont = new Font(Font.MONOSPACED, Font.BOLD, 22);
        Font textFont = new Font(Font.SANS_SERIF, Font.PLAIN, 16);
        Font legendFont = new Font(Font.SANS_SERIF, Font.ITALIC, 13);
        List<String> lines = wrap(problem, pg.getFontMetrics(textFont), width - 2 * MARGIN);
        List<String> legendLines = wrap(legend, pg.getFontMetrics(legendFont), width - 2 * MARGIN);
        StringBuilder answerText = new StringBuilder();
        for (int i = 0; i < answers.length; i++) {
            if (i > 0) answerText.append("    ");
            answerText.append("Part ").append(i + 1).append(": ").append(answers[i]);
        }
        pg.dispose();
        int header = MARGIN + 26 + lines.size() * 21 + 6 + legendLines.size() * 17 + (answers.length > 0 ? 26 : 0) + MARGIN;
        BufferedImage result = new BufferedImage(width, header + body.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = graphics(result);
        g.setColor(NIGHT);
        g.fillRect(0, 0, width, result.getHeight());
        int y = MARGIN + 20;
        g.setFont(titleFont);
        g.setColor(GREEN);
        g.drawString("2021 · Day " + day + ": " + title, MARGIN, y);
        g.setFont(textFont);
        g.setColor(TEXT);
        for (String line : lines) {
            y += 21;
            g.drawString(line, MARGIN, y);
        }
        y += 6;
        g.setFont(legendFont);
        g.setColor(SILVER);
        for (String line : legendLines) {
            y += 17;
            g.drawString(line, MARGIN, y);
        }
        if (answers.length > 0) {
            y += 26;
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 17));
            g.setColor(GOLD);
            g.drawString(answerText.toString(), MARGIN, y);
        }
        g.setColor(new Color(60, 60, 90));
        g.fillRect(0, header - 2, width, 2);
        g.drawImage(body, 0, header, null);
        g.dispose();
        File file = new File("images/2021/day" + day + ".png").getAbsoluteFile();
        try {
            if (!file.getParentFile().isDirectory() && !file.getParentFile().mkdirs()) throw new IOException("Cannot create " + file.getParent());
            ImageIO.write(result, "png", file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        System.out.println("Saved " + file);
    }

    private static BufferedImage scaled(BufferedImage image) {
        int w = image.getWidth();
        if (w >= MIN_WIDTH && w <= MAX_WIDTH) return image;
        boolean up = w < MIN_WIDTH;
        double factor = up ? Math.ceil((double) MIN_WIDTH / w) : (double) MAX_WIDTH / w;
        int nw = (int) Math.round(w * factor), nh = (int) Math.round(image.getHeight() * factor);
        BufferedImage result = new BufferedImage(nw, nh, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = result.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                up ? RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR : RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(image, 0, 0, nw, nh, null);
        g.dispose();
        return result;
    }

    private static List<String> wrap(String text, FontMetrics metrics, int width) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            if (!line.isEmpty() && metrics.stringWidth(line + " " + word) > width) {
                lines.add(line.toString());
                line.setLength(0);
            }
            if (!line.isEmpty()) line.append(' ');
            line.append(word);
        }
        if (!line.isEmpty()) lines.add(line.toString());
        return lines;
    }
}
