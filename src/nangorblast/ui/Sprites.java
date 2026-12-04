package nangorblast.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// pemuat gambar PNG untuk GUI: satu file per gambar atau per frame animasi, dikelompokkan per folder:
// assets/player pemain 1 (wizard) dan pemain 2 (knight), animasi idle dan run
// assets/enemy iblis kecil (chort, imp, wogol), Cerberus, Altair
// assets/tiles lantai, tembok, peti, switch, gate, laser, exit, tanda peringatan
// assets/item bom, power-up, ledakan
// assets/ui ikon bar atas dan hiasan dialog
// assets/scenes latar menu, naga, lava
// assets/forge tile untuk Map Maker
// nama dipanggil tanpa ".png", contoh: get("enemy/chort_idle_anim_f0") -> assets/enemy/chort_idle_anim_f0.png
// tiap file dibaca sekali lalu disimpan di Map
final class Sprites {
    private static final Logger log = LoggerFactory.getLogger(Sprites.class);
    private static final Path ROOT = Path.of("assets");

    private final Map<String, BufferedImage> cache = new HashMap<>();

    BufferedImage get(String name) {
        if (cache.containsKey(name)) {
            return cache.get(name);
        }
        Path file = ROOT.resolve(name + ".png");
        BufferedImage img = null;
        if (Files.exists(file)) {
            try {
                img = ImageIO.read(file.toFile());
            } catch (IOException e) {
                log.warn("gambar {} gagal dibaca", file, e);
            }
        } else {
            log.warn("gambar {} tidak ditemukan", file);
        }
        // yang gagal juga disimpan (null) supaya peringatannya tidak muncul terus tiap frame
        cache.put(name, img);
        return img;
    }

    // frame animasi berdasarkan waktu; prefix diakhiri tepat sebelum nomor frame
    // contoh: anim("enemy/chort_idle_anim_f", 4, 8) -> chort_idle_anim_f0..f3, 8 frame per detik
    BufferedImage anim(String prefix, int frames, int fps) {
        return anim(prefix, frames, fps, 0);
    }

    // offset dipakai supaya musuh yang berbeda tidak bergerak serempak
    BufferedImage anim(String prefix, int frames, int fps, int offset) {
        long tick = System.currentTimeMillis() * fps / 1000;
        return get(prefix + Math.floorMod(tick + offset, frames));
    }

    void draw(Graphics2D g2, BufferedImage img, double x, double y, double w, double h) {
        if (img == null) {
            // gambar tidak ada: kotak magenta supaya mudah ketahuan
            g2.setColor(new Color(200, 0, 200, 120));
            g2.fillRect((int) x, (int) y, (int) w, (int) h);
            return;
        }
        g2.drawImage(img, (int) Math.round(x), (int) Math.round(y), (int) Math.round(w), (int) Math.round(h), null);
    }

    // gambar dengan skala bulat (tiap pixel asli jadi scale x scale)
    void draw(Graphics2D g2, BufferedImage img, double x, double y, int scale) {
        if (img == null) {
            draw(g2, null, x, y, 16.0 * scale, 16.0 * scale);
            return;
        }
        draw(g2, img, x, y, img.getWidth() * scale, img.getHeight() * scale);
    }

    // sprite yang lebih tinggi dari satu kotak (pemain, musuh, peti) digambar rata bawah,
    // jadi kepalanya menjorok ke kotak di atasnya seperti game top-down pada umumnya
    void drawStanding(Graphics2D g2, BufferedImage img, double cellX, double cellY, double cell, double widthCells) {
        drawStanding(g2, img, cellX, cellY, cell, widthCells, false);
    }

    // flip = true: gambar dibalik kiri-kanan (sprite aslinya menghadap kanan)
    void drawStanding(Graphics2D g2, BufferedImage img, double cellX, double cellY, double cell, double widthCells,
                      boolean flip) {
        if (img == null) {
            draw(g2, null, cellX, cellY, cell, cell);
            return;
        }
        double w = cell * widthCells;
        double h = w * img.getHeight() / img.getWidth();
        int x1 = (int) Math.round(cellX + (cell - w) / 2);
        int y1 = (int) Math.round(cellY + cell - h);
        int x2 = (int) Math.round(x1 + w);
        int y2 = (int) Math.round(y1 + h);
        if (flip) {
            g2.drawImage(img, x2, y1, x1, y2, 0, 0, img.getWidth(), img.getHeight(), null);
        } else {
            g2.drawImage(img, x1, y1, x2, y2, 0, 0, img.getWidth(), img.getHeight(), null);
        }
    }
}
