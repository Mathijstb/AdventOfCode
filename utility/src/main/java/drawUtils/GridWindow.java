package drawUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;
import java.util.Map;

/**
 * A window showing a {@link GridDrawing}, scaled to fit. Use {@link #update} to animate. When there is no
 * screen (headless, e.g. in tests or CI) every method does nothing, so solutions never fail because of drawing.
 */
public class GridWindow<T> {

    private final GridDrawing<T> drawing;
    private final ImagePanel panel;

    GridWindow(String title, GridDrawing<T> drawing) {
        this.drawing = drawing;
        if (GraphicsEnvironment.isHeadless()) {
            panel = null;
            return;
        }
        panel = new ImagePanel(drawing.render());
        onEventThread(() -> {
            JFrame frame = new JFrame(title);
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.add(panel);
            Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
            BufferedImage image = panel.image;
            double scale = Math.min(1.0, Math.min(screen.width * 0.9 / image.getWidth(), screen.height * 0.85 / image.getHeight()));
            panel.setPreferredSize(new Dimension((int) (image.getWidth() * scale), (int) (image.getHeight() * scale)));
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    /** Draws new cells and then waits {@code pauseMillis}, for animations. */
    public void update(Map<Point, T> cells, int pauseMillis) {
        if (panel == null) return;
        drawing.cells(cells);
        panel.image = drawing.render();
        panel.repaint();
        if (pauseMillis > 0) {
            try {
                Thread.sleep(pauseMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private static void onEventThread(Runnable runnable) {
        try {
            EventQueue.invokeAndWait(runnable);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (InvocationTargetException e) {
            throw new IllegalStateException(e.getCause());
        }
    }

    private static class ImagePanel extends JPanel {
        private volatile BufferedImage image;

        ImagePanel(BufferedImage image) {
            this.image = image;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            BufferedImage current = image;
            double scale = Math.min((double) getWidth() / current.getWidth(), (double) getHeight() / current.getHeight());
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.drawImage(current, 0, 0, (int) (current.getWidth() * scale), (int) (current.getHeight() * scale), null);
        }
    }
}
