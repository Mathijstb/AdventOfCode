package drawUtils;

import javax.imageio.*;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.metadata.IIOMetadataNode;
import javax.imageio.stream.ImageOutputStream;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Writes an animated GIF, one frame at a time: {@code try (var gif = new GifWriter("out.gif", 50)) { gif.add(image); }}.
 * All frames should have the same size (use {@link GridDrawing#bounds(java.awt.Rectangle)}).
 */
public class GifWriter implements AutoCloseable {

    private final ImageWriter writer;
    private final ImageOutputStream output;
    private final int delayMillis;
    private boolean first = true;

    public GifWriter(String fileName, int delayMillis) {
        this.delayMillis = delayMillis;
        this.writer = ImageIO.getImageWritersBySuffix("gif").next();
        try {
            File file = GridDrawing.outputFile(fileName);
            if (file.exists() && !file.delete()) throw new IOException("Cannot overwrite " + fileName);
            this.output = ImageIO.createImageOutputStream(file);
            writer.setOutput(output);
            writer.prepareWriteSequence(null);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public void add(BufferedImage frame) {
        try {
            ImageWriteParam param = writer.getDefaultWriteParam();
            IIOMetadata metadata = writer.getDefaultImageMetadata(ImageTypeSpecifier.createFromRenderedImage(frame), param);
            String format = metadata.getNativeMetadataFormatName();
            IIOMetadataNode root = (IIOMetadataNode) metadata.getAsTree(format);
            IIOMetadataNode control = child(root, "GraphicControlExtension");
            control.setAttribute("disposalMethod", "none");
            control.setAttribute("userInputFlag", "FALSE");
            control.setAttribute("transparentColorFlag", "FALSE");
            control.setAttribute("delayTime", Integer.toString(Math.max(1, delayMillis / 10)));
            control.setAttribute("transparentColorIndex", "0");
            if (first) {
                IIOMetadataNode loop = new IIOMetadataNode("ApplicationExtension");
                loop.setAttribute("applicationID", "NETSCAPE");
                loop.setAttribute("authenticationCode", "2.0");
                loop.setUserObject(new byte[]{1, 0, 0});
                child(root, "ApplicationExtensions").appendChild(loop);
                first = false;
            }
            metadata.setFromTree(format, root);
            writer.writeToSequence(new IIOImage(frame, null, metadata), param);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void close() {
        try {
            writer.endWriteSequence();
            output.close();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } finally {
            writer.dispose();
        }
    }

    private static IIOMetadataNode child(IIOMetadataNode root, String name) {
        for (int i = 0; i < root.getLength(); i++) {
            if (root.item(i).getNodeName().equalsIgnoreCase(name)) return (IIOMetadataNode) root.item(i);
        }
        IIOMetadataNode node = new IIOMetadataNode(name);
        root.appendChild(node);
        return node;
    }
}
