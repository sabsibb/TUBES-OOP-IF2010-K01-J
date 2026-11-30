package nangorblast.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import nangorblast.core.GameState;
import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.world.Block;
import nangorblast.world.GameMap;
import nangorblast.world.Tile;

// tampilan GUI (bonus B01) pakai Swing
// data game disalin dulu di thread game-loop, Swing cuma menggambar salinannya
public class GuiRenderer implements Renderer {
    private static final int CELL = 40;
    private static final int TEXT_HEIGHT = 300;
    private static final Font CELL_FONT = new Font(Font.MONOSPACED, Font.BOLD, 20);
    private static final Font TEXT_FONT = new Font(Font.MONOSPACED, Font.PLAIN, 15);
    private static final Color BACKGROUND = new Color(24, 24, 32);
    private static final Map<Character, Color> COLORS = new HashMap<>();

    static {
        COLORS.put('#', new Color(70, 72, 84));
        COLORS.put('D', new Color(150, 100, 60));
        COLORS.put('.', new Color(205, 205, 195));
        COLORS.put('X', new Color(70, 170, 90));
        COLORS.put('S', new Color(230, 190, 50));
        COLORS.put('G', new Color(180, 50, 60));
        COLORS.put('g', new Color(140, 200, 140));
        COLORS.put('L', new Color(150, 80, 190));
        COLORS.put('!', new Color(240, 140, 40));
        COLORS.put('*', new Color(250, 120, 30));
        COLORS.put('P', new Color(60, 120, 220));
        COLORS.put('E', new Color(210, 60, 60));
        COLORS.put('B', new Color(120, 20, 30));
        COLORS.put('l', new Color(200, 180, 215));
    }

    private final MenuScreen menuScreen;
    private final JFrame frame;
    private final Canvas canvas;
    private volatile Snapshot snapshot = new Snapshot(null, null, List.of());

    public GuiRenderer(MenuScreen menu) {
        this.menuScreen = menu;
        this.canvas = new Canvas();
        this.frame = new JFrame("Nangor Blast");
        // komponen Swing harus dibuat di thread Swing
        runOnSwing(() -> {
            canvas.setPreferredSize(new Dimension(GameMap.COLS * CELL, GameMap.ROWS * CELL + TEXT_HEIGHT));
            canvas.setFocusable(true);
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.add(canvas);
            frame.pack();
            frame.setResizable(false);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    // dipanggil di thread game-loop: salin data, lalu minta Swing menggambar ulang
    @Override
    public void render(Game game) {
        char[][] cells = null;
        Position cursor = null;
        List<String> lines = new ArrayList<>();
        GameState s = game.getGameState();
        if (s == GameState.PLAYING || s == GameState.PAUSED || s == GameState.WIN || s == GameState.LOSE) {
            cells = copyMap(game);
            lines.add("Waktu: " + game.getTimer().getRemainingSeconds() + " s");
            // nanti: skor dari game.getScore() (Jevon)
            // nanti: nyawa dan jenis bomb terpilih tiap pemain dari game.getPlayers() (Jevon)
            lines.add("");
        }
        if (s == GameState.MAP_MAKER) {
            cells = menuScreen.getMapMaker().getCells();
            cursor = menuScreen.getMapMaker().getCursor();
        }
        lines.addAll(menuScreen.getLines(game));
        snapshot = new Snapshot(cells, cursor, List.copyOf(lines));
        SwingUtilities.invokeLater(canvas::repaint);
    }

    @Override
    public void close() {
        SwingUtilities.invokeLater(frame::dispose);
    }

    // komponen yang menerima tombol, dipakai GuiInputHandler punya sab
    public Component getComponent() {
        return canvas;
    }

    private char[][] copyMap(Game game) {
        GameMap map = game.getCurrentMap();
        Map<Position, Character> over = overlay(game);
        char[][] cells = new char[GameMap.ROWS][GameMap.COLS];
        for (int r = 1; r <= GameMap.ROWS; r++) {
            for (int c = 1; c <= GameMap.COLS; c++) {
                Position p = new Position(r, c);
                cells[r - 1][c - 1] = over.getOrDefault(p, symbolAt(map, p));
            }
        }
        return cells;
    }

    // simbol benda yang menimpa peta, yang ditambah belakangan menang
    private Map<Position, Character> overlay(Game game) {
        Map<Position, Character> over = new HashMap<>();
        // nanti: power-up dari game.getPowerUpSpawner() (Jevon)
        // nanti: bomb dan ledakan '*' dari game.getBombSystem() (Jevon)
        // nanti: musuh 'E' dan boss 'B' dari game.getEnemyManager() (Farrel)
        // nanti: pemain 'P' dari game.getPlayers() (Jevon)
        return over;
    }

    private char symbolAt(GameMap map, Position p) {
        Block b = map.getBlock(p);
        if (b != null && b.isActive()) {
            return b.symbol();
        }
        Tile t = map.getTile(p);
        return (t == null) ? ' ' : t.symbol();
    }

    private static void runOnSwing(Runnable task) {
        if (SwingUtilities.isEventDispatchThread()) {
            task.run();
            return;
        }
        try {
            SwingUtilities.invokeAndWait(task);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("jendela GUI gagal dibuat", e.getCause());
        }
    }

    // salinan data yang aman dibaca thread Swing
    private record Snapshot(char[][] cells, Position cursor, List<String> lines) {
    }

    // panel tempat menggambar, berjalan di thread Swing
    private final class Canvas extends JPanel {
        private static final long serialVersionUID = 1L;

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(BACKGROUND);
            g2.fillRect(0, 0, getWidth(), getHeight());

            Snapshot snap = snapshot;
            int y = 0;
            if (snap.cells() != null) {
                drawMap(g2, snap.cells());
                if (snap.cursor() != null) {
                    drawCursor(g2, snap.cursor());
                }
                y = GameMap.ROWS * CELL;
            }
            drawLines(g2, snap.lines(), y);
        }

        private void drawMap(Graphics2D g2, char[][] cells) {
            g2.setFont(CELL_FONT);
            FontMetrics fm = g2.getFontMetrics();
            for (int r = 0; r < cells.length; r++) {
                for (int c = 0; c < cells[r].length; c++) {
                    char ch = cells[r][c];
                    int x = c * CELL;
                    int y = r * CELL;
                    g2.setColor(COLORS.getOrDefault(ch, new Color(230, 210, 90)));
                    g2.fillRect(x, y, CELL, CELL);
                    g2.setColor(BACKGROUND);
                    g2.drawRect(x, y, CELL, CELL);
                    if (ch != '.' && ch != '#') {
                        g2.setColor(Color.WHITE);
                        String text = String.valueOf(ch);
                        g2.drawString(text, x + (CELL - fm.stringWidth(text)) / 2, y + (CELL + fm.getAscent()) / 2 - 3);
                    }
                }
            }
        }

        // kotak kuning tebal di petak yang sedang diedit Map Maker
        private void drawCursor(Graphics2D g2, Position cursor) {
            g2.setColor(Color.YELLOW);
            g2.setStroke(new BasicStroke(4));
            g2.drawRect((cursor.col() - 1) * CELL + 2, (cursor.row() - 1) * CELL + 2, CELL - 4, CELL - 4);
            g2.setStroke(new BasicStroke(1));
        }

        private void drawLines(Graphics2D g2, List<String> lines, int top) {
            g2.setFont(TEXT_FONT);
            g2.setColor(Color.WHITE);
            FontMetrics fm = g2.getFontMetrics();
            int maxWidth = getWidth() - 24;
            int y = top + fm.getHeight() + 6;
            for (String line : lines) {
                for (String part : wrap(line, fm, maxWidth)) {
                    g2.drawString(part, 12, y);
                    y += fm.getHeight();
                }
            }
        }

        // pecah kalimat panjang supaya tidak terpotong di pinggir jendela
        private List<String> wrap(String line, FontMetrics fm, int maxWidth) {
            if (fm.stringWidth(line) <= maxWidth) {
                return List.of(line);
            }
            List<String> parts = new ArrayList<>();
            StringBuilder cur = new StringBuilder();
            for (String word : line.split(" ", -1)) {
                String next = (cur.length() == 0) ? word : cur + " " + word;
                if (cur.length() > 0 && fm.stringWidth(next) > maxWidth) {
                    parts.add(cur.toString());
                    cur = new StringBuilder(word);
                } else {
                    cur = new StringBuilder(next);
                }
            }
            parts.add(cur.toString());
            return parts;
        }
    }
}