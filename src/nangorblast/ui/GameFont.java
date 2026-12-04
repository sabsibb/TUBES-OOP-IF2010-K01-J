package nangorblast.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.RenderingHints;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// font teks GUI: Press Start 2P (SIL Open Font License 1.1), dibaca dari assets/fonts/PressStart2P-Regular.ttf
// font ini dirancang di kisi 8 pixel, jadi ukurannya selalu kelipatan 8 supaya hurufnya tetap tajam:
// scale 1 = 8 px, scale 2 = 16 px, scale 3 = 24 px, dan seterusnya
// kalau file font tidak ada, dipakai font monospace bawaan Java supaya game tetap jalan
final class GameFont {
    private static final Logger log = LoggerFactory.getLogger(GameFont.class);
    private static final Path FILE = Path.of("assets", "fonts", "PressStart2P-Regular.ttf");
    private static final int GRID = 8;

    private static final Font BASE = load();
    private static final Map<Integer, Font> SIZES = new HashMap<>();

    private GameFont() {
    }

    private static Font load() {
        try {
            return Font.createFont(Font.TRUETYPE_FONT, FILE.toFile());
        } catch (IOException | FontFormatException e) {
            log.warn("font {} gagal dibaca, memakai font monospace bawaan", FILE, e);
            return new Font(Font.MONOSPACED, Font.BOLD, GRID);
        }
    }

    private static Font font(int scale) {
        return SIZES.computeIfAbsent(scale, s -> BASE.deriveFont((float) (s * GRID)));
    }

    // lebar teks dalam pixel (teks selalu ditulis huruf besar)
    static int width(Graphics2D g2, String text, int scale) {
        return g2.getFontMetrics(font(scale)).stringWidth(text.toUpperCase());
    }

    static void drawCentered(Graphics2D g2, String text, int cx, int y, int scale, Paint fill, Color outline) {
        draw(g2, text, cx - width(g2, text, scale) / 2, y, scale, fill, outline);
    }

    // y = batas atas huruf; urutan gambar: bayangan, garis tepi (8 arah), lalu isi huruf
    static void draw(Graphics2D g2, String text, int x, int y, int scale, Paint fill, Color outline) {
        String s = text.toUpperCase();
        Font f = font(scale);
        Object oldHint = g2.getRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING);
        // tanpa anti-aliasing supaya tepi huruf pixel tetap tajam
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g2.setFont(f);
        int base = y + scale * 7;
        if (outline != null) {
            g2.setColor(new Color(0, 0, 0, 140));
            g2.drawString(s, x + scale, base + scale * 2);
            g2.setColor(outline);
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (dx != 0 || dy != 0) {
                        g2.drawString(s, x + dx * scale, base + dy * scale);
                    }
                }
            }
        }
        g2.setPaint(fill);
        g2.drawString(s, x, base);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, oldHint);
    }
}
