package ch.anton.stationboard;

import ch.anton.stationboard.model.Departure;
import ch.anton.stationboard.util.TimeFormatter;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.List;

public class ScreenRenderer {
    private static final int W = 480, H = 320, ROWS = 8, ROW_H = H / ROWS, PAD = 10;
    private static final Color YELLOW = new Color(255, 200, 0);

    private final BufferedImage image = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
    private final byte[] buffer = new byte[W * H * 2];
    private final Font font = new Font(Font.SANS_SERIF, Font.BOLD, 24);
    private final RandomAccessFile fb;

    public ScreenRenderer(String device) throws IOException {
        fb = new RandomAccessFile(device, "rw");
    }

    public void draw(List<Departure> departures) {
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, W, H);
        g.setColor(YELLOW);
        g.setFont(font);
        FontMetrics fm = g.getFontMetrics();
        int destX = PAD + fm.stringWidth("888") + 12;

        for (int i = 0; i < Math.min(ROWS, departures.size()); i++) {
            Departure d = departures.get(i);
            int y = i * ROW_H + (ROW_H - fm.getHeight()) / 2 + fm.getAscent();
            String min = TimeFormatter.countdown(d.time());
            int minX = W - PAD - fm.stringWidth(min);

            g.drawString(d.line(), PAD, y);
            g.drawString(fit(d.destination(), fm, minX - PAD - destX), destX, y);
            g.drawString(min, minX, y);
        }
        g.dispose();
        writeToScreen();
    }

    // drops "Zürich, " and cuts with "…" if the name is still too wide
    private static String fit(String s, FontMetrics fm, int maxWidth) {
        s = s.replaceFirst("^Zürich, ", "");
        if (fm.stringWidth(s) <= maxWidth) return s;
        while (!s.isEmpty() && fm.stringWidth(s + "…") > maxWidth) {
            s = s.substring(0, s.length() - 1);
        }
        return s + "…";
    }

    // converts the image to RGB565 (little-endian) and writes it to /dev/fb1
    private void writeToScreen() {
        int i = 0;
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                int rgb = image.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF, gr = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
                int p = ((r >> 3) << 11) | ((gr >> 2) << 5) | (b >> 3);
                buffer[i++] = (byte) p;
                buffer[i++] = (byte) (p >> 8);
            }
        }
        try {
            fb.seek(0);
            fb.write(buffer);
        } catch (IOException e) {
            System.err.println("Screen write failed: " + e);
        }
    }
}
