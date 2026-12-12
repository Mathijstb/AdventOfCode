package drawUtils;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.function.Consumer;

/**
 * A live window drawing a grid with a paint function per value. Without a screen (headless) nothing is shown.
 * For new code prefer {@link GridDrawing}, which also saves PNGs and GIFs.
 */
public class DrawGrid<T> {

    private JFrame frame;
    private GridPanel<T> gridPanel;

    public DrawGrid(String title, Class<T> c, Map<Point, T> pointTypeMap, T defaultValue, Map<T, Consumer<DrawParameters>> paintMap) {
        if (GraphicsEnvironment.isHeadless()) return;
        EventQueue.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ClassNotFoundException | InstantiationException | IllegalAccessException |
                     UnsupportedLookAndFeelException ex) {
                throw new RuntimeException("Error!");
            }
            frame = new JFrame(title);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            gridPanel = new GridPanel<>(c, pointTypeMap, defaultValue, paintMap);
            gridPanel.setBackground(Color.white);
            frame.add(gridPanel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    public void setPointTypeMap(Map<Point, T> pointTypeMap) {
        if (GraphicsEnvironment.isHeadless()) return;
        EventQueue.invokeLater(() -> gridPanel.pointTypeMap = pointTypeMap);
    }

    public void repaint(int sleepTime) {
        try {
            Thread.sleep(sleepTime);
        } catch (InterruptedException e) {
            throw new RuntimeException("Interrupted");
        }
        if (!GraphicsEnvironment.isHeadless()) EventQueue.invokeLater(() -> frame.repaint());
    }

    public void setLocation(int x, int y) {
        if (!GraphicsEnvironment.isHeadless()) EventQueue.invokeLater(() -> frame.setLocation(x, y));
    }

    public void setSize(int width, int height) {
        if (!GraphicsEnvironment.isHeadless()) EventQueue.invokeLater(() -> frame.setSize(width, height));
    }

    /** Draws the grid offscreen (no window) with the same paint map and saves it as a PNG file. */
    public static <T> void saveImage(String fileName, Class<T> c, Map<Point, T> pointTypeMap, T defaultValue,
                                     Map<T, Consumer<DrawParameters>> paintMap, int blockSize) {
        Grid<T> grid = new Grid<>(c, pointTypeMap, defaultValue);
        GridPanel<T> panel = new GridPanel<>(c, pointTypeMap, defaultValue, paintMap);
        int size = Math.max(grid.getWidth(), grid.getHeight()) * blockSize + 4;
        panel.setSize(size, size);
        BufferedImage image = new BufferedImage(grid.getWidth() * blockSize, grid.getHeight() * blockSize, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, image.getWidth(), image.getHeight());
        panel.paintComponent(g2d);
        g2d.dispose();
        try {
            ImageIO.write(image, "png", GridDrawing.outputFile(fileName));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public record DrawParameters(Graphics2D g2d, Point gridPoint, Point drawPoint, int blockSize) { }

    public static class GridPanel<T> extends JPanel {

        private final Class<T> c;
        private Map<Point, T> pointTypeMap;
        private final T defaultValue;
        private final Map<T, Consumer<DrawParameters>> paintMap;

        public GridPanel(Class<T> c, Map<Point, T> pointTypeMap, T defaultValue, Map<T, Consumer<DrawParameters>> paintMap) {
            this.c = c;
            this.pointTypeMap = pointTypeMap;
            this.defaultValue = defaultValue;
            this.paintMap = paintMap;
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(2880, 1800);
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setBackground(Color.WHITE);
            Grid<T> grid = new Grid<>(c, pointTypeMap, defaultValue);
            int stateSize = Math.max(grid.getHeight(), grid.getWidth());

            int blockSize = Math.min(getWidth() - 4, getHeight() - 4) / (stateSize);
            for (int i = 0; i < grid.getHeight(); i++) {
                T[] row = grid.getRow(i);
                for (int j = 0; j < row.length; j++) {
                    T pointType = row[j];
                    int x = j * blockSize;
                    int y = i * blockSize;
                    if (paintMap.containsKey(pointType)) {
                        paintMap.get(pointType).accept(new DrawParameters(g2d, new Point(j, i), new Point(x, y), blockSize));
                    }
                }
            }
        }
    }
}
