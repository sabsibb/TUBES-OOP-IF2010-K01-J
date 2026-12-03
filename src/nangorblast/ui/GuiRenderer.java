package nangorblast.ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import nangorblast.core.GameState;
import nangorblast.core.Position;
import nangorblast.enemy.Altair;
import nangorblast.enemy.Boss;
import nangorblast.enemy.Enemy;
import nangorblast.enemy.EnemyManager;
import nangorblast.engine.Game;
import nangorblast.player.Bomb;
import nangorblast.player.Player;
import nangorblast.player.PowerUp;
import nangorblast.world.Block;
import nangorblast.world.GameMap;
import nangorblast.world.Tile;

// tampilan GUI (bonus B01) pakai Swing: pixel art kafe gua The Black Fortress di bawah Nangor Falls
// data game disalin dulu di thread game-loop, Swing cuma menggambar salinannya
public class GuiRenderer implements Renderer {
    private static final int CELL = 48;
    private static final int PIXEL = CELL / 16;
    private static final int MAP_W = GameMap.COLS * CELL;
    private static final int MAP_H = GameMap.ROWS * CELL;
    private static final int BAR_H = 120;
    private static final int WIN_H = MAP_H + BAR_H;
    private static final int TOTAL_SECONDS = 300;

    private static final Color INK = new Color(8, 8, 16);
    private static final Color GOLD = new Color(240, 196, 92);
    private static final Color BRONZE = new Color(138, 102, 52);
    private static final Color CREAM = new Color(250, 238, 205);
    private static final Color EMBER = new Color(255, 138, 48);
    private static final Color ANOMALY = new Color(170, 92, 255);
    private static final Color NEON = new Color(255, 80, 160);
    private static final Color CYAN = new Color(80, 240, 225);
    private static final Color CRIMSON = new Color(200, 46, 60);
    private static final Color TEXT = new Color(222, 218, 232);
    private static final Color MUTED = new Color(140, 136, 160);
    private static final Color PANEL = new Color(14, 12, 24, 228);

    private static final Font TEXT_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 15);
    private static final Font OPTION_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 16);
    private static final Font FLAVOR_FONT = new Font(Font.SERIF, Font.ITALIC, 16);
    private static final Font SMALL_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    private static final Pattern OPTION = Pattern.compile("^(> |  )(\\d+)\\. (.*)$");

    // kalimat kecil di bawah judul tiap pilihan menu utama
    private static final String[] MAIN_FLAVOR = {
        "Walk in. Wreck the rating.",
        "Bring a friend. Double the reviews.",
        "Open a branch of your own.",
        "Visit the branch you built.",
        "Read the house rules first.",
        "Leave quietly... for now.",
    };

    // sprite 16x16; tiap huruf satu warna, titik berarti transparan
    // Deeper: topi, jaket, dan ponsel untuk menulis review
    private static final String[] DEEPER = {
        "................",
        ".....nnnnnn.....",
        "....nnnnnnnn....",
        "....nnnnnnnnnnn.",
        "....hssssssh....",
        "....sskssks.....",
        "....ssssssss....",
        ".....sskkss.....",
        "....vvvvvvvv....",
        "...vvvwwvvvvv.ff",
        "...svvwwvvvvssfF",
        "....vvvvvvvv..ff",
        ".....bbbbbb.....",
        ".....bb..bb.....",
        "....kkk..kkk....",
        "................",
    };
    // anomali
    private static final String[] WAITER = {
        "................",
        "......pppp......",
        "....pPPPPPPp....",
        "...pPPPPPPPPp...",
        "...pPggPPggPp...",
        "...pPggPPggPp.ww",
        "...pPPPPPPPPp.ww",
        "...pPPPkkPPPpyyy",
        "...pPPrRRrPPpP..",
        "...pPwwwwwwPp...",
        "...pPwwwwwwPp...",
        "...pPwwwwwwPp...",
        "...pPwwwwwwPp...",
        "...pPpPPpPPpp...",
        "...p.p.pp.p.p...",
        "................",
    };
    // Cerberus
    private static final String[] BOUNCER = {
        "................",
        "....dddddddd....",
        "...dDDDDDDDDd...",
        "...dDDDDDDDDd...",
        "...dkkkkkkkkd...",
        "...dkwkkkwkkd.r.",
        "...dDDDDDDDDdr..",
        "....dDDkkDDd....",
        ".dddddddddddddd.",
        "dDDDDDDyyDDDDDDd",
        "dDDDDDDyyDDDDDDd",
        "dDDdDDDDDDDDdDDd",
        "dDDdDDDDDDDDdDDd",
        "dd.dDDDDDDDDd.dd",
        "...dDDd..dDDd...",
        "...ddd....ddd...",
    };
    // Altair
    private static final String[] OWNER = {
        ".....kkkkkk.....",
        ".....kkkkkk.....",
        ".....rrrrrr.....",
        "...kkkkkkkkkk...",
        "...qQQQQQQQQq...",
        "...qQccQQyyQq...",
        "...qQccQQyyQq...",
        "...qQQwwwwQQq...",
        ".qqqqqqqqqqqqqq.",
        "qQQQQQQccQQQQQQq",
        "qQQQQQQccQQQQQQq",
        "qQQqQQQQQQQQqQQq",
        "qQQqQQQQQQQQqQQq",
        "qq.qQQQQQQQQq.qq",
        "...qQQq..qQQq...",
        "...qqq....qqq...",
    };
    private static final Map<Character, Color> SPRITE_COLORS = new HashMap<>();

    static {
        SPRITE_COLORS.put('k', INK);
        SPRITE_COLORS.put('n', new Color(230, 70, 110));
        SPRITE_COLORS.put('h', new Color(92, 56, 40));
        SPRITE_COLORS.put('s', new Color(238, 196, 160));
        SPRITE_COLORS.put('v', new Color(40, 150, 140));
        SPRITE_COLORS.put('b', new Color(50, 52, 80));
        SPRITE_COLORS.put('f', new Color(30, 30, 44));
        SPRITE_COLORS.put('F', new Color(120, 250, 240));
        SPRITE_COLORS.put('p', new Color(60, 28, 96));
        SPRITE_COLORS.put('P', new Color(128, 70, 196));
        SPRITE_COLORS.put('g', new Color(150, 255, 170));
        SPRITE_COLORS.put('w', new Color(248, 244, 236));
        SPRITE_COLORS.put('y', new Color(244, 190, 70));
        SPRITE_COLORS.put('r', new Color(220, 40, 60));
        SPRITE_COLORS.put('R', new Color(255, 110, 120));
        SPRITE_COLORS.put('d', new Color(26, 12, 22));
        SPRITE_COLORS.put('D', new Color(88, 30, 52));
        SPRITE_COLORS.put('q', new Color(14, 18, 52));
        SPRITE_COLORS.put('Q', new Color(44, 66, 150));
        SPRITE_COLORS.put('c', new Color(120, 230, 255));
    }

    private final MenuScreen menuScreen;
    private final JFrame frame;
    private final Canvas canvas;
    private volatile Snapshot snapshot = new Snapshot(GameState.MENU, null, null, List.of(), 0, List.of(), null, 0, -1, '.', null);

    public GuiRenderer(MenuScreen menu) {
        this.menuScreen = menu;
        this.canvas = new Canvas();
        this.frame = new JFrame("Nangor Blast");
        // komponen Swing harus dibuat di thread Swing
        runOnSwing(() -> {
            canvas.setPreferredSize(new Dimension(MAP_W, WIN_H));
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
        GameState s = game.getGameState();
        char[][] cells = null;
        Position cursor = null;
        char brush = '.';
        String makerMessage = null;
        if (s == GameState.PLAYING || s == GameState.PAUSED || s == GameState.WIN || s == GameState.LOSE) {
            cells = copyMap(game);
        } else if (s == GameState.MAP_MAKER) {
            MapMaker maker = menuScreen.getMapMaker();
            cells = maker.getCells();
            cursor = maker.getCursor();
            brush = maker.getBrush();
            makerMessage = maker.getMessage();
        }
        List<PlayerInfo> players = new ArrayList<>();
        BossInfo boss = null;
        int enemiesLeft = 0;
        int score = -1;
        if (cells != null && s != GameState.MAP_MAKER) {
            for (Player p : game.getPlayers()) {
                players.add(new PlayerInfo(p.getIndex() + 1, p.getLives(), p.getSelectedBombType().name(),
                        p.getActiveBombs(), p.getBombCapacity(), p.getBlastRange(), p.hasRemoteDetonator(),
                        p.isAlive(), p.isWaitingRespawn()));
            }
            EnemyManager enemies = game.getEnemyManager();
            if (enemies != null) {
                enemiesLeft = enemies.getEnemies().size();
                Boss b = enemies.getCurrentBoss();
                if (b != null) {
                    boss = new BossInfo(b.getClass().getSimpleName(), b.getHealth(), b.getMaxHealth(),
                            b.getCurrentPhase(), b.isVulnerable());
                }
            }
            score = game.getScore().getValue();
        }
        snapshot = new Snapshot(s, cells, cursor, List.copyOf(menuScreen.getLines(game)),
                game.getTimer().getRemainingSeconds(), List.copyOf(players), boss, enemiesLeft, score,
                brush, makerMessage);
        SwingUtilities.invokeLater(canvas::repaint);
    }

    @Override
    public void close() {
        SwingUtilities.invokeLater(frame::dispose);
    }

    // komponen yang menerima tombol, dipakai GuiInputHandler milik Sab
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

    // simbol benda yang menimpa peta; yang ditambah belakangan menang,
    // jadi peringatan dan serangan ditaruh paling akhir supaya tidak tertimpa pemain
    private Map<Position, Character> overlay(Game game) {
        Map<Position, Character> over = new HashMap<>();
        for (PowerUp u : game.getPowerUpSpawner().getPowerUps()) {
            if (u.isActive()) {
                over.put(u.getPosition(), u.symbol());
            }
        }
        for (Bomb b : game.getBombSystem().getBombs()) {
            if (b.isActive()) {
                over.put(b.getPosition(), b.symbol());
            }
        }
        EnemyManager enemies = game.getEnemyManager();
        if (enemies != null) {
            for (Enemy e : enemies.getEnemies()) {
                over.put(e.getPosition(), 'E');
            }
            Boss boss = enemies.getCurrentBoss();
            if (boss != null) {
                // 'A' khusus GUI supaya Altair digambar beda dari Cerberus
                over.put(boss.getPosition(), boss instanceof Altair ? 'A' : 'B');
            }
        }
        for (Player p : game.getPlayers()) {
            if (p.isAlive() && !p.isWaitingRespawn()) {
                // '2' khusus GUI untuk pemain kedua
                over.put(p.getPosition(), p.getIndex() == 0 ? 'P' : '2');
            }
        }
        for (Position p : game.getBombSystem().getExplosionTiles()) {
            over.put(p, '*');
        }
        if (enemies != null) {
            for (Position p : enemies.getAttackTiles()) {
                over.put(p, '*');
            }
            for (Position p : enemies.getWarningTiles()) {
                over.put(p, '!');
            }
        }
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

    // salinan data yang aman dibaca thread Swing; score -1 berarti bukan layar permainan
    private record Snapshot(GameState state, char[][] cells, Position cursor, List<String> lines,
                            int timeLeft, List<PlayerInfo> players, BossInfo boss, int enemiesLeft,
                            int score, char brush, String makerMessage) {
    }

    private record PlayerInfo(int number, int lives, String bomb, int activeBombs, int capacity,
                              int range, boolean remote, boolean alive, boolean respawning) {
    }

    private record BossInfo(String name, int health, int maxHealth, int phase, boolean vulnerable) {
    }

    // panel tempat menggambar, berjalan di thread Swing
    private final class Canvas extends JPanel {
        private static final long serialVersionUID = 1L;

        // pemandangan menu digambar sekali saja, lalu dipakai ulang
        private transient BufferedImage scene;

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(INK);
            g2.fillRect(0, 0, getWidth(), getHeight());

            Snapshot snap = snapshot;
            switch (snap.state()) {
                case MENU -> drawMenu(g2, snap.lines());
                case PLAYING -> {
                    drawWorld(g2, snap.cells(), 120);
                    drawHud(g2, snap);
                    drawBottomBar(g2, snap);
                }
                case PAUSED -> {
                    drawWorld(g2, snap.cells(), 120);
                    drawHud(g2, snap);
                    drawBottomBar(g2, snap);
                    veil(g2, new Color(4, 4, 12, 170));
                    drawPanel(g2, snap.lines(), 146, 120, MAP_W - 292, GOLD, "...your coffee is getting cold.");
                }
                case WIN, LOSE -> {
                    drawWorld(g2, snap.cells(), 120);
                    drawHud(g2, snap);
                    drawBottomBar(g2, snap);
                    drawResult(g2, snap.state() == GameState.WIN, snap.lines());
                }
                case MAP_MAKER -> {
                    drawWorld(g2, snap.cells(), 35);
                    drawCursor(g2, snap.cursor());
                    drawMakerBar(g2, snap);
                }
                default -> { }
            }
        }

        // ---------------------------------------------------------------- menu

        private void drawMenu(Graphics2D g2, List<String> lines) {
            drawScene(g2);
            boolean main = !lines.isEmpty() && lines.get(0).contains("NANGOR BLAST");
            if (main) {
                drawLogo(g2);
                List<String> rest = new ArrayList<>(lines.subList(1, lines.size()));
                rest.removeIf(l -> l.startsWith("Beneath Nangor Falls"));
                String flavor = selectedFlavor(rest);
                drawPanel(g2, rest, 146, 198, MAP_W - 292, GOLD, flavor);
            } else {
                veil(g2, new Color(4, 4, 12, 120));
                drawPanel(g2, lines, 56, 40, MAP_W - 112, GOLD, null);
            }
        }

        private String selectedFlavor(List<String> lines) {
            for (String line : lines) {
                Matcher m = OPTION.matcher(line);
                if (m.matches() && m.group(1).startsWith(">")) {
                    int i = Integer.parseInt(m.group(2)) - 1;
                    return (i >= 0 && i < MAIN_FLAVOR.length) ? MAIN_FLAVOR[i] : null;
                }
            }
            return null;
        }

        private void drawLogo(Graphics2D g2) {
            PixelFont.drawCentered(g2, "NANGOR", MAP_W / 2, 26, 7,
                    new GradientPaint(0, 26, Color.WHITE, 0, 75, CREAM), INK);
            PixelFont.drawCentered(g2, "BLAST", MAP_W / 2, 88, 9,
                    new GradientPaint(0, 88, new Color(255, 196, 80), 0, 151, new Color(220, 60, 40)), INK);
            g2.setFont(FLAVOR_FONT);
            g2.setColor(CREAM);
            centered(g2, "Beneath Nangor Falls, a hidden gem is going viral.", MAP_W / 2, 182);
        }

        // pemandangan malam: air terjun Nangor, benteng hitam yang jadi kafe viral, papan neon, dan antrean anomali
        // digambar kecil lalu diperbesar supaya terlihat seperti pixel art
        private void drawScene(Graphics2D g2) {
            if (scene == null) {
                scene = paintScene();
            }
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.drawImage(scene, 0, 0, MAP_W, WIN_H, null);
        }

        private BufferedImage paintScene() {
            int w = MAP_W / 4;
            int h = WIN_H / 4;
            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D s = img.createGraphics();
            s.setPaint(new GradientPaint(0, 0, new Color(10, 8, 30), 0, h * 0.7f, new Color(70, 26, 70)));
            s.fillRect(0, 0, w, h);
            Random rnd = new Random(7);
            for (int i = 0; i < 70; i++) {
                s.setColor(new Color(255, 250, 230, 90 + rnd.nextInt(160)));
                s.fillRect(rnd.nextInt(w), rnd.nextInt(h / 2), 1, 1);
            }
            // bulan
            s.setColor(new Color(255, 240, 200, 40));
            s.fillOval(4, 2, 26, 26);
            s.setColor(new Color(246, 232, 196));
            s.fillOval(9, 7, 16, 16);
            // tebing dan air terjun Nangor di kiri
            s.setColor(new Color(22, 16, 34));
            s.fillPolygon(new int[] {0, 34, 40, 36, 0}, new int[] {40, 44, 80, h, h}, 5);
            for (int i = 0; i < 6; i++) {
                s.setColor(i % 2 == 0 ? new Color(150, 210, 255, 170) : new Color(90, 150, 220, 150));
                s.fillRect(8 + i * 4, 46, 3, h - 46);
            }
            s.setColor(new Color(200, 230, 255, 70));
            s.fillOval(0, 112, 48, 18);
            // cahaya neon pink di belakang benteng
            s.setPaint(new RadialGradientPaint(92f, 72f, 50f, new float[] {0f, 1f},
                    new Color[] {new Color(255, 80, 160, 110), new Color(255, 80, 160, 0)}));
            s.fillRect(36, 20, 116, 110);
            // benteng hitam
            s.setColor(new Color(10, 8, 18));
            s.fillRect(64, 74, 56, 50);
            s.fillRect(56, 62, 14, 62);
            s.fillRect(114, 58, 14, 66);
            s.fillRect(86, 46, 12, 30);
            s.fillPolygon(new int[] {84, 92, 100}, new int[] {46, 28, 46}, 3);
            s.fillPolygon(new int[] {54, 63, 72}, new int[] {62, 50, 62}, 3);
            s.fillPolygon(new int[] {112, 121, 130}, new int[] {58, 44, 58}, 3);
            for (int bx = 64; bx < 120; bx += 6) {
                s.fillRect(bx, 70, 3, 4);
            }
            // jendela kafe yang hangat
            s.setColor(new Color(255, 190, 90));
            int[][] windows = {{60, 70}, {60, 82}, {118, 66}, {118, 80}, {90, 54}, {70, 96}, {108, 96}};
            for (int[] win : windows) {
                s.fillRect(win[0], win[1], 3, 3);
            }
            // papan neon di atas gerbang
            s.setColor(new Color(8, 6, 12));
            s.fillRect(70, 77, 44, 17);
            s.setColor(NEON);
            s.drawRect(70, 77, 43, 16);
            PixelFont.drawCentered(s, "CAFE", 92, 79, 1, NEON, new Color(8, 6, 12));
            s.setColor(new Color(255, 214, 110));
            for (int i = 0; i < 5; i++) {
                s.fillRect(81 + i * 5, 88, 3, 3);
            }
            // gerbang yang terbuka dengan cahaya dari dalam
            s.setColor(new Color(255, 170, 80));
            s.fillRect(86, 104, 12, 20);
            s.setColor(new Color(255, 220, 150));
            s.fillRect(89, 108, 6, 16);
            // lampu tumbler dari benteng ke pohon
            for (int i = 0; i < 4; i++) {
                int lx = 128 + i * 2;
                int ly = 64 + (int) (Math.sin(i / 25.0 * Math.PI) * 10);
                s.setColor(i % 3 == 0 ? NEON : (i % 3 == 1 ? CYAN : new Color(255, 214, 110)));
                s.fillRect(lx, ly, 1, 1);
            }
            for (int i = 0; i < 14; i++) {
                int lx = 36 + i * 2;
                int ly = 58 + (int) (Math.sin(i / 13.0 * Math.PI) * 8);
                s.setColor(i % 2 == 0 ? new Color(255, 214, 110) : NEON);
                s.fillRect(lx, ly, 1, 1);
            }
            // papan neon besar di kanan: nama kafe dan rating viralnya
            s.setColor(new Color(30, 24, 34));
            s.fillRect(149, 76, 2, 30);
            s.setColor(new Color(8, 6, 12));
            s.fillRect(134, 50, 32, 26);
            s.setColor(NEON);
            s.drawRect(134, 50, 31, 25);
            PixelFont.drawCentered(s, "CAFE", 150, 53, 1, NEON, new Color(8, 6, 12));
            s.setColor(new Color(255, 214, 110));
            for (int i = 0; i < 5; i++) {
                s.fillRect(137 + i * 6, 63, 3, 3);
                s.fillRect(138 + i * 6, 62, 1, 1);
            }
            s.setColor(CYAN);
            s.fillRect(140, 69, 20, 1);
            // jalan menuju gerbang
            s.setColor(new Color(30, 22, 40));
            s.fillPolygon(new int[] {86, 98, 122, 62}, new int[] {124, 124, h, h}, 4);
            // antrean anomali yang mau masuk kafe
            int[][] queue = {{100, 126}, {106, 132}, {98, 138}, {110, 140}, {90, 144}, {116, 146}};
            for (int[] q : queue) {
                s.setColor(new Color(110, 60, 170));
                s.fillRect(q[0], q[1], 5, 5);
                s.fillRect(q[0] + 1, q[1] - 1, 3, 1);
                s.setColor(new Color(150, 255, 170));
                s.fillRect(q[0] + 1, q[1] + 1, 1, 1);
                s.fillRect(q[0] + 3, q[1] + 1, 1, 1);
            }
            // pohon pinus di kanan
            for (int i = 0; i < 4; i++) {
                int tx = 136 + i * 11;
                int base = h - rnd.nextInt(8);
                int th = 46 + rnd.nextInt(24);
                s.setColor((i % 2 == 0) ? new Color(10, 22, 18) : new Color(14, 30, 24));
                for (int k = 0; k < 4; k++) {
                    int ty = base - th + k * th / 4;
                    int half = 5 + k * 3;
                    s.fillPolygon(new int[] {tx - half, tx, tx + half}, new int[] {ty + th / 3, ty, ty + th / 3}, 3);
                }
            }
            // kabut dan kunang-kunang
            for (int y = 104; y < 136; y += 6) {
                s.setColor(new Color(200, 170, 230, 16));
                s.fillRect(0, y, w, 4);
            }
            for (int i = 0; i < 20; i++) {
                s.setColor(i % 3 == 0 ? new Color(255, 120, 190, 200) : new Color(160, 255, 170, 190));
                s.fillRect(rnd.nextInt(w), 90 + rnd.nextInt(h - 90), 1, 1);
            }
            s.dispose();
            return img;
        }

        private void drawResult(Graphics2D g2, boolean win, List<String> lines) {
            Color accent = win ? GOLD : CRIMSON;
            veil(g2, win ? new Color(20, 14, 0, 160) : new Color(30, 0, 6, 180));
            g2.setPaint(new RadialGradientPaint(MAP_W / 2f, 120f, 300f, new float[] {0f, 1f},
                    new Color[] {new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 110), new Color(0, 0, 0, 0)}));
            g2.fillRect(0, 0, MAP_W, WIN_H);
            String title = win ? "PERMANENTLY CLOSED" : "BANNED FOR LIFE";
            GradientPaint fill = win
                    ? new GradientPaint(0, 80, Color.WHITE, 0, 108, GOLD)
                    : new GradientPaint(0, 80, new Color(255, 170, 170), 0, 108, CRIMSON);
            PixelFont.drawCentered(g2, title, MAP_W / 2, 80, 4, fill, INK);
            g2.setFont(FLAVOR_FONT);
            g2.setColor(CREAM);
            String sub = win
                    ? "One star. The hidden gem is gone, and Uncle Frod is thrilled."
                    : "Mebel: \"Deeper?! ...did they just ban you for life?\"";
            centered(g2, sub, MAP_W / 2, 142);
            List<String> rest = lines.isEmpty() ? lines : lines.subList(1, lines.size());
            drawPanel(g2, rest, 146, 170, MAP_W - 292, accent, null);
        }

        // ---------------------------------------------------------------- peta

        // peta, lalu lapisan gelap dengan lubang cahaya dari pemain, pintu keluar, bel, laser, dan papan neon
        private void drawWorld(Graphics2D g2, char[][] cells, int darkness) {
            List<float[]> lights = new ArrayList<>();
            for (int r = 0; r < cells.length; r++) {
                for (int c = 0; c < cells[r].length; c++) {
                    char ch = cells[r][c];
                    drawCell(g2, ch, c * CELL, r * CELL, r, c);
                    float cx = c * CELL + CELL / 2f;
                    float cy = r * CELL + CELL / 2f;
                    switch (ch) {
                        case 'P', '2' -> lights.add(new float[] {cx, cy, CELL * 3.2f});
                        case 'X' -> lights.add(new float[] {cx, cy, CELL * 2.0f});
                        case 'S' -> lights.add(new float[] {cx, cy, CELL * 1.3f});
                        case 'L', '*', '!' -> lights.add(new float[] {cx, cy, CELL * 1.4f});
                        case 'o', 'O', 'R' -> lights.add(new float[] {cx, cy, CELL * 1.1f});
                        case '#' -> {
                            if (hasTorch(r, c)) {
                                lights.add(new float[] {cx, cy, CELL * 1.6f});
                            }
                        }
                        default -> { }
                    }
                }
            }
            BufferedImage dark = new BufferedImage(MAP_W, MAP_H, BufferedImage.TYPE_INT_ARGB);
            Graphics2D d = dark.createGraphics();
            d.setColor(new Color(4, 6, 20, darkness));
            d.fillRect(0, 0, MAP_W, MAP_H);
            d.setComposite(AlphaComposite.DstOut);
            for (float[] l : lights) {
                d.setPaint(new RadialGradientPaint(l[0], l[1], l[2], new float[] {0f, 1f},
                        new Color[] {new Color(0, 0, 0, 230), new Color(0, 0, 0, 0)}));
                d.fillOval((int) (l[0] - l[2]), (int) (l[1] - l[2]), (int) (l[2] * 2), (int) (l[2] * 2));
            }
            d.dispose();
            g2.drawImage(dark, 0, 0, null);
        }

        private boolean hasTorch(int r, int c) {
            return (r * 7 + c * 3) % 11 == 0 && r > 0;
        }

        private void drawCell(Graphics2D g2, char ch, int x, int y, int r, int c) {
            if (ch == '#') {
                drawWall(g2, x, y, r, c);
                return;
            }
            drawFloor(g2, x, y, r, c);
            switch (ch) {
                case 'D' -> drawTable(g2, x, y);
                case 'X' -> drawExit(g2, x, y);
                case 'S' -> drawSwitch(g2, x, y);
                case 'G' -> drawSeal(g2, x, y, true);
                case 'g' -> drawSeal(g2, x, y, false);
                case 'L', 'l' -> drawLaser(g2, x, y, ch);
                case '!' -> drawWarning(g2, x, y);
                case 'o', 'O', 'R' -> drawBomb(g2, x, y, ch);
                case 'P' -> drawSprite(g2, DEEPER, x, y);
                case '2' -> {
                    drawSprite(g2, DEEPER, x, y);
                    tag(g2, x, y, "2", CYAN);
                }
                case 'E' -> {
                    glow(g2, x, y, ANOMALY, 90);
                    drawSprite(g2, WAITER, x, y);
                }
                case 'B' -> {
                    glow(g2, x, y, CRIMSON, 120);
                    drawSprite(g2, BOUNCER, x, y);
                }
                case 'A' -> {
                    glow(g2, x, y, new Color(90, 170, 255), 120);
                    drawSprite(g2, OWNER, x, y);
                }
                case '*' -> drawBlast(g2, x, y);
                case ':' -> drawRouteDot(g2, x, y);
                case '.' -> { }
                default -> drawItem(g2, x, y, ch);
            }
        }

        // lantai kafe: ubin kotak-kotak di atas batu gua, kadang ada bekas cangkir kopi
        private void drawFloor(Graphics2D g2, int x, int y, int r, int c) {
            int half = CELL / 2;
            for (int i = 0; i < 2; i++) {
                for (int j = 0; j < 2; j++) {
                    boolean dark = (i + j + r + c) % 2 == 0;
                    g2.setColor(dark ? new Color(30, 22, 36) : new Color(52, 38, 56));
                    g2.fillRect(x + i * half, y + j * half, half, half);
                }
            }
            g2.setColor(new Color(20, 14, 24));
            g2.fillRect(x, y + CELL - PIXEL, CELL, PIXEL);
            g2.fillRect(x + CELL - PIXEL, y, PIXEL, CELL);
            if ((r * 5 + c) % 7 == 0) {
                g2.setColor(new Color(120, 74, 44, 150));
                g2.setStroke(new BasicStroke(PIXEL));
                g2.drawOval(x + PIXEL * 8, y + PIXEL * 8, PIXEL * 5, PIXEL * 5);
                g2.setStroke(new BasicStroke(1));
            }
        }

        // dinding gua dengan lampu tumbler di bagian atas; sebagian dipasangi papan neon cangkir kopi
        private void drawWall(Graphics2D g2, int x, int y, int r, int c) {
            g2.setColor(new Color(24, 20, 26));
            g2.fillRect(x, y, CELL, CELL);
            g2.setColor(new Color(40, 34, 42));
            for (int i = 0; i < 5; i++) {
                int bx = ((r * 3 + c * 5 + i * 7) % 12) + 1;
                int by = ((r * 7 + c * 3 + i * 5) % 9) + 4;
                g2.fillRect(x + bx * PIXEL, y + by * PIXEL, PIXEL * 3, PIXEL * 2);
            }
            g2.setColor(new Color(60, 52, 60));
            g2.fillRect(x, y, CELL, PIXEL * 2);
            // kabel lampu dan bohlam warna-warni
            g2.setColor(new Color(16, 12, 16));
            g2.fillRect(x, y + PIXEL * 2, CELL, PIXEL / 2 + 1);
            Color[] bulbs = {new Color(255, 214, 110), NEON, CYAN};
            for (int i = 0; i < 4; i++) {
                g2.setColor(bulbs[(i + c) % 3]);
                px(g2, x, y, 1 + i * 4, 3, null);
            }
            if (hasTorch(r, c)) {
                g2.setColor(new Color(10, 8, 12));
                g2.fillRect(x + PIXEL * 3, y + PIXEL * 6, PIXEL * 10, PIXEL * 8);
                g2.setColor(NEON);
                g2.fillRect(x + PIXEL * 5, y + PIXEL * 9, PIXEL * 5, PIXEL);
                g2.fillRect(x + PIXEL * 5, y + PIXEL * 9, PIXEL, PIXEL * 4);
                g2.fillRect(x + PIXEL * 9, y + PIXEL * 9, PIXEL, PIXEL * 4);
                g2.fillRect(x + PIXEL * 5, y + PIXEL * 12, PIXEL * 5, PIXEL);
                g2.fillRect(x + PIXEL * 10, y + PIXEL * 10, PIXEL * 2, PIXEL);
                g2.fillRect(x + PIXEL * 11, y + PIXEL * 10, PIXEL, PIXEL * 2);
                g2.setColor(CYAN);
                px(g2, x, y, 6, 7, null);
                px(g2, x, y, 8, 7, null);
                px(g2, x, y, 7, 8, null);
            }
        }

        // meja kafe pelanggan anomali; hancur kalau terkena ledakan review
        private void drawTable(Graphics2D g2, int x, int y) {
            g2.setColor(new Color(40, 24, 18));
            g2.fillRect(x + PIXEL * 4, y + PIXEL * 9, PIXEL, PIXEL * 6);
            g2.fillRect(x + PIXEL * 11, y + PIXEL * 9, PIXEL, PIXEL * 6);
            g2.setColor(INK);
            g2.fillOval(x + PIXEL, y + PIXEL * 5, PIXEL * 14, PIXEL * 6);
            g2.setColor(new Color(236, 226, 206));
            g2.fillOval(x + PIXEL * 2, y + PIXEL * 5, PIXEL * 12, PIXEL * 5);
            g2.setColor(new Color(200, 50, 70));
            for (int i = 3; i < 13; i += 3) {
                px(g2, x, y, i, 7, null);
            }
            g2.fillRect(x + PIXEL * 2, y + PIXEL * 9, PIXEL * 12, PIXEL);
            // cangkir dan lilin kecil di atas meja
            g2.setColor(new Color(248, 244, 236));
            g2.fillRect(x + PIXEL * 4, y + PIXEL * 3, PIXEL * 3, PIXEL * 3);
            px(g2, x, y, 7, 4, null);
            g2.setColor(new Color(110, 70, 40));
            g2.fillRect(x + PIXEL * 4, y + PIXEL * 3, PIXEL * 3, PIXEL);
            g2.setColor(new Color(255, 214, 110));
            px(g2, x, y, 10, 3, null);
            g2.setColor(new Color(240, 230, 210));
            g2.fillRect(x + PIXEL * 10, y + PIXEL * 4, PIXEL, PIXEL * 2);
        }

        // pintu keluar kayu dengan papan neon EXIT hijau di atasnya
        private void drawExit(Graphics2D g2, int x, int y) {
            g2.setColor(INK);
            g2.fillRect(x + PIXEL * 2, y + PIXEL, PIXEL * 12, PIXEL * 4);
            PixelFont.drawCentered(g2, "EXIT", x + CELL / 2, y + PIXEL + 2, 1, new Color(110, 255, 140), INK);
            g2.setColor(new Color(60, 36, 26));
            g2.fillRect(x + PIXEL * 3, y + PIXEL * 6, PIXEL * 10, PIXEL * 10);
            g2.setColor(new Color(96, 60, 40));
            g2.fillRect(x + PIXEL * 4, y + PIXEL * 7, PIXEL * 8, PIXEL * 9);
            g2.setColor(new Color(76, 46, 30));
            g2.fillRect(x + PIXEL * 4, y + PIXEL * 11, PIXEL * 8, PIXEL);
            g2.setColor(new Color(244, 190, 70));
            px(g2, x, y, 10, 12, null);
            g2.setColor(new Color(255, 220, 140, 160));
            g2.fillRect(x + PIXEL * 4, y + CELL - PIXEL, PIXEL * 8, PIXEL);
        }

        // switch: bel layanan emas di atas alas bundar
        private void drawSwitch(Graphics2D g2, int x, int y) {
            g2.setColor(new Color(20, 14, 20));
            g2.fillOval(x + PIXEL * 2, y + PIXEL * 9, PIXEL * 12, PIXEL * 5);
            g2.setColor(new Color(150, 110, 50));
            g2.fillRect(x + PIXEL * 3, y + PIXEL * 10, PIXEL * 10, PIXEL * 2);
            g2.setPaint(new GradientPaint(x, y + PIXEL * 4, new Color(255, 230, 140), x, y + PIXEL * 10, new Color(200, 140, 40)));
            g2.fillArc(x + PIXEL * 4, y + PIXEL * 5, PIXEL * 8, PIXEL * 10, 0, 180);
            g2.setColor(new Color(244, 190, 70));
            g2.fillRect(x + PIXEL * 7, y + PIXEL * 3, PIXEL * 2, PIXEL * 2);
            g2.setColor(Color.WHITE);
            px(g2, x, y, 6, 6, null);
            g2.setColor(CYAN);
            px(g2, x, y, 2, 4, null);
            px(g2, x, y, 13, 4, null);
            px(g2, x, y, 3, 2, null);
            px(g2, x, y, 12, 2, null);
        }

        // gate: tali beludru merah antara dua tiang emas; kalau terbuka talinya terlepas
        private void drawSeal(Graphics2D g2, int x, int y, boolean closed) {
            Color gold = new Color(244, 190, 70);
            Color rope = new Color(200, 30, 60);
            g2.setColor(gold);
            g2.fillRect(x + PIXEL * 2, y + PIXEL * 3, PIXEL * 2, PIXEL * 11);
            g2.fillRect(x + PIXEL * 12, y + PIXEL * 3, PIXEL * 2, PIXEL * 11);
            g2.fillRect(x + PIXEL, y + PIXEL * 14, PIXEL * 4, PIXEL);
            g2.fillRect(x + PIXEL * 11, y + PIXEL * 14, PIXEL * 4, PIXEL);
            g2.setColor(new Color(255, 230, 150));
            px(g2, x, y, 2, 2, null);
            px(g2, x, y, 3, 2, null);
            px(g2, x, y, 12, 2, null);
            px(g2, x, y, 13, 2, null);
            g2.setColor(rope);
            if (closed) {
                int[] sag = {4, 5, 5, 6, 6, 6, 6, 5, 5, 4};
                for (int i = 0; i < sag.length; i++) {
                    g2.fillRect(x + PIXEL * (3 + i), y + PIXEL * sag[i], PIXEL, PIXEL * 2);
                }
            } else {
                g2.fillRect(x + PIXEL * 4, y + PIXEL * 5, PIXEL, PIXEL * 7);
                g2.fillRect(x + PIXEL * 5, y + PIXEL * 11, PIXEL, PIXEL * 2);
            }
        }

        // sinar keamanan neon pink: menyala, mati, atau berkedip peringatan
        private void drawLaser(Graphics2D g2, int x, int y, char ch) {
            g2.setColor(new Color(40, 30, 44));
            g2.fillRect(x + PIXEL, y + CELL / 2 - PIXEL * 2, PIXEL * 2, PIXEL * 4);
            g2.fillRect(x + CELL - PIXEL * 3, y + CELL / 2 - PIXEL * 2, PIXEL * 2, PIXEL * 4);
            if (ch == 'L') {
                g2.setColor(new Color(255, 80, 160, 90));
                g2.fillRect(x, y + CELL / 2 - PIXEL * 2, CELL, PIXEL * 4);
                g2.setColor(new Color(255, 200, 230));
                g2.fillRect(x, y + CELL / 2 - PIXEL / 2 - 1, CELL, PIXEL);
            } else if (ch == '!') {
                g2.setColor(EMBER);
                for (int i = 1; i < 16; i += 3) {
                    px(g2, x, y, i, 7, null);
                }
            }
        }

        // jejak rute tercepat di Map Maker: titik neon cyan di tengah tile
        private void drawRouteDot(Graphics2D g2, int x, int y) {
            g2.setColor(new Color(80, 240, 225, 70));
            g2.fillOval(x + CELL / 2 - PIXEL * 3, y + CELL / 2 - PIXEL * 3, PIXEL * 6, PIXEL * 6);
            g2.setColor(CYAN);
            g2.fillRect(x + CELL / 2 - PIXEL, y + CELL / 2 - PIXEL, PIXEL * 2, PIXEL * 2);
        }

        // peringatan serangan: tile merah transparan dengan bingkai dan tanda seru
        private void drawWarning(Graphics2D g2, int x, int y) {
            g2.setColor(new Color(255, 60, 60, 80));
            g2.fillRect(x, y, CELL, CELL);
            g2.setColor(new Color(255, 90, 80));
            for (int i = 0; i < CELL; i += PIXEL * 2) {
                g2.fillRect(x + i, y, PIXEL, PIXEL);
                g2.fillRect(x + i, y + CELL - PIXEL, PIXEL, PIXEL);
                g2.fillRect(x, y + i, PIXEL, PIXEL);
                g2.fillRect(x + CELL - PIXEL, y + i, PIXEL, PIXEL);
            }
            PixelFont.drawCentered(g2, "!", x + CELL / 2, y + CELL / 2 - 7, 2, new Color(255, 120, 110), INK);
        }

        // bom: Normal hitam, Pumped merah lebih besar, Remote dengan antena dan lampu cyan
        private void drawBomb(Graphics2D g2, int x, int y, char ch) {
            int size = (ch == 'O') ? PIXEL * 11 : PIXEL * 9;
            int bx = x + (CELL - size) / 2;
            int by = y + CELL - size - PIXEL * 2;
            g2.setColor(INK);
            g2.fillOval(bx - 2, by - 2, size + 4, size + 4);
            g2.setColor(ch == 'O' ? new Color(170, 30, 50) : new Color(40, 36, 56));
            g2.fillOval(bx, by, size, size);
            g2.setColor(new Color(255, 255, 255, 90));
            g2.fillOval(bx + PIXEL * 2, by + PIXEL * 2, PIXEL * 2, PIXEL * 2);
            int top = by - PIXEL * 2;
            g2.setColor(new Color(140, 110, 70));
            g2.fillRect(x + CELL / 2 - PIXEL / 2, top, PIXEL, PIXEL * 2);
            if (ch == 'R') {
                g2.setColor(CYAN);
                g2.fillRect(x + CELL / 2 - PIXEL, top - PIXEL * 2, PIXEL * 2, PIXEL * 2);
            } else {
                g2.setColor(EMBER);
                g2.fillRect(x + CELL / 2 - PIXEL, top - PIXEL, PIXEL * 2, PIXEL);
                g2.setColor(new Color(255, 240, 160));
                g2.fillRect(x + CELL / 2, top - PIXEL * 2, PIXEL, PIXEL);
            }
        }

        // label kecil di pojok tile, dipakai untuk menandai pemain kedua
        private void tag(Graphics2D g2, int x, int y, String text, Color color) {
            g2.setColor(INK);
            g2.fillRect(x + CELL - 14, y, 14, 14);
            PixelFont.drawCentered(g2, text, x + CELL - 7, y + 3, 1, color, INK);
        }

        private void drawBlast(Graphics2D g2, int x, int y) {
            g2.setPaint(new RadialGradientPaint(x + CELL / 2f, y + CELL / 2f, CELL * 0.65f, new float[] {0f, 0.5f, 1f},
                    new Color[] {Color.WHITE, new Color(255, 190, 80, 230), new Color(255, 90, 30, 0)}));
            g2.fillRect(x, y, CELL, CELL);
        }

        // power-up: kristal kecil bercahaya dengan huruf jenisnya
        private void drawItem(Graphics2D g2, int x, int y, char ch) {
            glow(g2, x, y, GOLD, 90);
            int cx = x + CELL / 2;
            int cy = y + CELL / 2;
            g2.setColor(GOLD);
            g2.fillPolygon(new int[] {cx, cx + 11, cx, cx - 11}, new int[] {cy - 14, cy, cy + 14, cy}, 4);
            g2.setColor(INK);
            g2.setFont(SMALL_FONT.deriveFont(Font.BOLD));
            centered(g2, String.valueOf(ch), cx, cy + 5);
        }

        private void glow(Graphics2D g2, int x, int y, Color c, int alpha) {
            g2.setPaint(new RadialGradientPaint(x + CELL / 2f, y + CELL / 2f, CELL * 0.7f, new float[] {0f, 1f},
                    new Color[] {new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha), new Color(c.getRed(), c.getGreen(), c.getBlue(), 0)}));
            g2.fillRect(x - CELL / 4, y - CELL / 4, CELL + CELL / 2, CELL + CELL / 2);
        }

        private void drawSprite(Graphics2D g2, String[] sprite, int x, int y) {
            for (int j = 0; j < sprite.length; j++) {
                for (int i = 0; i < sprite[j].length(); i++) {
                    Color c = SPRITE_COLORS.get(sprite[j].charAt(i));
                    if (c != null) {
                        px(g2, x, y, i, j, c);
                    }
                }
            }
        }

        // satu "pixel" pixel art = kotak PIXEL x PIXEL
        private void px(Graphics2D g2, int x, int y, int i, int j, Color c) {
            if (c != null) {
                g2.setColor(c);
            }
            g2.fillRect(x + i * PIXEL, y + j * PIXEL, PIXEL, PIXEL);
        }

        private void drawCursor(Graphics2D g2, Position cursor) {
            if (cursor == null) {
                return;
            }
            int x = (cursor.col() - 1) * CELL;
            int y = (cursor.row() - 1) * CELL;
            g2.setColor(new Color(255, 220, 120, 60));
            g2.fillRect(x, y, CELL, CELL);
            g2.setColor(GOLD);
            int len = PIXEL * 4;
            int t = PIXEL;
            g2.fillRect(x, y, len, t);
            g2.fillRect(x, y, t, len);
            g2.fillRect(x + CELL - len, y, len, t);
            g2.fillRect(x + CELL - t, y, t, len);
            g2.fillRect(x, y + CELL - t, len, t);
            g2.fillRect(x, y + CELL - len, t, len);
            g2.fillRect(x + CELL - len, y + CELL - t, len, t);
            g2.fillRect(x + CELL - t, y + CELL - len, t, len);
        }

        // ---------------------------------------------------------------- HUD

        // tiga lencana terpisah di baris atas: nyawa (kiri), waktu (tengah), skor (kanan)
        private void drawHud(Graphics2D g2, Snapshot snap) {
            // satu pemain: deretan hati; co-op: tiap pemain satu hati dan angka supaya tetap muat satu baris
            List<PlayerInfo> players = snap.players();
            if (players.size() == 1) {
                PlayerInfo p = players.get(0);
                int hearts = Math.max(3, p.lives());
                badge(g2, 8, 6, 22 + hearts * 26);
                for (int i = 0; i < hearts; i++) {
                    drawHeart(g2, 18 + i * 26, 15, i < p.lives());
                }
            } else if (!players.isEmpty()) {
                int x = 8;
                for (PlayerInfo p : players) {
                    String count = "x" + p.lives();
                    int w = 66 + PixelFont.width(count, 2);
                    badge(g2, x, 6, w);
                    PixelFont.draw(g2, "P" + p.number(), x + 8, 17, 2, p.number() == 1 ? GOLD : CYAN, INK);
                    drawHeart(g2, x + 34, 15, p.alive());
                    PixelFont.draw(g2, count, x + 58, 17, 2, CREAM, INK);
                    x += w + 6;
                }
            }
            String time = String.valueOf(snap.timeLeft());
            int tw = 52 + PixelFont.width(time, 3);
            badge(g2, MAP_W / 2 - tw / 2, 6, tw);
            drawHourglass(g2, MAP_W / 2 - tw / 2 + 12, 13, snap.timeLeft() <= 30);
            Color timeColor = snap.timeLeft() <= 30 ? new Color(255, 110, 100) : CREAM;
            PixelFont.draw(g2, time, MAP_W / 2 - tw / 2 + 40, 15, 3, timeColor, INK);
            if (snap.score() >= 0) {
                String score = String.valueOf(snap.score());
                int sw = 50 + PixelFont.width(score, 3);
                badge(g2, MAP_W - sw - 8, 6, sw);
                drawStar(g2, MAP_W - sw + 4, 14);
                PixelFont.draw(g2, score, MAP_W - sw + 30, 15, 3, GOLD, INK);
            }
        }

        private void badge(Graphics2D g2, int x, int y, int w) {
            g2.setColor(new Color(10, 9, 18, 220));
            g2.fillRect(x, y, w, 36);
            g2.setColor(BRONZE);
            g2.fillRect(x, y, w, 2);
            g2.fillRect(x, y + 34, w, 2);
            g2.fillRect(x, y, 2, 36);
            g2.fillRect(x + w - 2, y, 2, 36);
            g2.setColor(GOLD);
            g2.fillRect(x, y, 4, 4);
            g2.fillRect(x + w - 4, y, 4, 4);
            g2.fillRect(x, y + 32, 4, 4);
            g2.fillRect(x + w - 4, y + 32, 4, 4);
        }

        private void drawHeart(Graphics2D g2, int x, int y, boolean full) {
            String[] heart = {".##.##.", "#######", "#######", ".#####.", "..###..", "...#..."};
            g2.setColor(full ? new Color(230, 50, 70) : new Color(70, 60, 80));
            for (int j = 0; j < heart.length; j++) {
                for (int i = 0; i < heart[j].length(); i++) {
                    if (heart[j].charAt(i) == '#') {
                        g2.fillRect(x + i * 3, y + j * 3, 3, 3);
                    }
                }
            }
            if (full) {
                g2.setColor(new Color(255, 170, 180));
                g2.fillRect(x + 3, y + 3, 3, 3);
            }
        }

        private void drawHourglass(Graphics2D g2, int x, int y, boolean urgent) {
            String[] glass = {"#######", ".#...#.", "..#.#..", "...#...", "..#.#..", ".#...#.", "#######"};
            for (int j = 0; j < glass.length; j++) {
                for (int i = 0; i < glass[j].length(); i++) {
                    if (glass[j].charAt(i) == '#') {
                        g2.setColor(BRONZE);
                        g2.fillRect(x + i * 3, y + j * 3, 3, 3);
                    }
                }
            }
            g2.setColor(urgent ? new Color(255, 110, 100) : GOLD);
            g2.fillRect(x + 6, y + 15, 9, 3);
            g2.fillRect(x + 9, y + 9, 3, 3);
        }

        private void drawStar(Graphics2D g2, int x, int y) {
            String[] star = {"...#...", "..###..", "#######", ".#####.", "..###..", ".##.##.", ".#...#."};
            g2.setColor(GOLD);
            for (int j = 0; j < star.length; j++) {
                for (int i = 0; i < star[j].length(); i++) {
                    if (star[j].charAt(i) == '#') {
                        g2.fillRect(x + i * 3, y + j * 3, 3, 3);
                    }
                }
            }
        }

        // ---------------------------------------------------------------- panel bawah

        // panel bawah: nama kafe, status tiap pemain, boss yang aktif, dan musuh tersisa
        private void drawBottomBar(Graphics2D g2, Snapshot snap) {
            bottomPanel(g2);
            PixelFont.draw(g2, "THE BLACK FORTRESS CAFE", 16, MAP_H + 12, 2, GOLD, INK);
            drawRating(g2, MAP_W - 92, MAP_H + 10);
            g2.setFont(SMALL_FONT);
            int y = MAP_H + 46;
            for (PlayerInfo p : snap.players()) {
                g2.setColor(p.number() == 1 ? GOLD : CYAN);
                g2.drawString("P" + p.number(), 16, y);
                g2.setColor(p.alive() ? CREAM : MUTED);
                String status = !p.alive() ? "   out" : (p.respawning() ? "   respawning..." : "");
                g2.drawString("lives " + p.lives() + "/" + Player.MAX_LIVES
                        + "     bomb " + p.bomb()
                        + "     bombs " + p.activeBombs() + "/" + p.capacity()
                        + "     range " + p.range()
                        + "     remote " + (p.remote() ? "yes" : "no") + status, 48, y);
                y += 20;
            }
            BossInfo boss = snap.boss();
            int bossY = MAP_H + BAR_H - 14;
            if (boss != null) {
                g2.setColor(boss.vulnerable() ? new Color(255, 120, 110) : CREAM);
                String head = boss.name().toUpperCase() + "   phase " + boss.phase();
                g2.drawString(head, 16, bossY);
                int barX = 16 + g2.getFontMetrics().stringWidth(head) + 12;
                for (int i = 0; i < boss.maxHealth(); i++) {
                    g2.setColor(i < boss.health() ? new Color(220, 50, 70) : new Color(60, 50, 70));
                    g2.fillRect(barX + i * 18, bossY - 11, 14, 12);
                }
                int after = barX + boss.maxHealth() * 18 + 8;
                g2.setColor(CREAM);
                g2.drawString(boss.health() + "/" + boss.maxHealth()
                        + (boss.vulnerable() ? "   VULNERABLE!" : ""), after, bossY);
            } else {
                g2.setColor(MUTED);
                g2.drawString("p  pause     Leave a 1-star review on every anomaly, then find the exit (X).", 16, bossY);
            }
            g2.setColor(CREAM);
            String left = "waiters left: " + snap.enemiesLeft();
            g2.drawString(left, MAP_W - 108 - g2.getFontMetrics().stringWidth(left), MAP_H + 24);
        }

        // rating kafe: satu bintang terisi, empat kosong
        private void drawRating(Graphics2D g2, int x, int y) {
            String[] star = {"...#...", "..###..", "#######", ".#####.", "..###..", ".##.##.", ".#...#."};
            for (int n = 0; n < 5; n++) {
                g2.setColor(n == 0 ? GOLD : new Color(80, 70, 96));
                for (int j = 0; j < star.length; j++) {
                    for (int i = 0; i < star[j].length(); i++) {
                        if (star[j].charAt(i) == '#') {
                            g2.fillRect(x + n * 16 + i * 2, y + j * 2, 2, 2);
                        }
                    }
                }
            }
        }

        private void drawMakerBar(Graphics2D g2, Snapshot snap) {
            bottomPanel(g2);
            char[] brushes = {'.', '#', 'D', 'P', 'E', 'B', 'X', 'S', 'G', 'L'};
            int size = 34;
            int x = 14;
            for (char b : brushes) {
                drawMiniTile(g2, b, x, MAP_H + 12, size);
                if (b == snap.brush()) {
                    g2.setColor(GOLD);
                    g2.setStroke(new BasicStroke(3));
                    g2.drawRect(x - 3, MAP_H + 9, size + 6, size + 6);
                    g2.setStroke(new BasicStroke(1));
                }
                x += size + 8;
            }
            PixelFont.draw(g2, "NEW", x + 4, MAP_H + 14, 2, GOLD, INK);
            PixelFont.draw(g2, "BRANCH", x + 4, MAP_H + 32, 2, GOLD, INK);
            g2.setFont(TEXT_FONT);
            g2.setColor(CREAM);
            String msg = snap.makerMessage() == null ? "" : snap.makerMessage();
            List<String> parts = wrap(g2, msg, MAP_W - 28);
            int y = MAP_H + 70;
            for (String part : parts.subList(0, Math.min(2, parts.size()))) {
                g2.drawString(part, 14, y);
                y += 18;
            }
            g2.setFont(SMALL_FONT);
            g2.setColor(MUTED);
            g2.drawString("w a s d  move    space  place    e  brush    f  save    r  route    p  save+play    ESC  leave", 14, MAP_H + BAR_H - 8);
        }

        private void drawMiniTile(Graphics2D g2, char ch, int x, int y, int size) {
            AffineTransform old = g2.getTransform();
            g2.translate(x, y);
            g2.scale(size / (double) CELL, size / (double) CELL);
            drawCell(g2, ch, 0, 0, 1, 1);
            g2.setTransform(old);
        }

        private void bottomPanel(Graphics2D g2) {
            g2.setPaint(new GradientPaint(0, MAP_H, new Color(22, 18, 34), 0, WIN_H, INK));
            g2.fillRect(0, MAP_H, MAP_W, BAR_H);
            g2.setColor(BRONZE);
            g2.fillRect(0, MAP_H, MAP_W, 3);
            g2.setColor(GOLD);
            for (int x = 0; x < MAP_W; x += 48) {
                g2.fillRect(x + 22, MAP_H - 1, 4, 5);
            }
        }

        // ---------------------------------------------------------------- panel menu

        // panel berisi baris dari MenuScreen: judul, kalimat kecil, pilihan menu, pesan error, atau teks biasa
        private void drawPanel(Graphics2D g2, List<String> lines, int x, int y, int w, Color accent, String flavor) {
            List<String[]> rows = new ArrayList<>();
            g2.setFont(TEXT_FONT);
            boolean titled = false;
            for (String line : lines) {
                if (line.startsWith("===")) {
                    rows.add(new String[] {"title", line.replace("=", "").trim()});
                    titled = true;
                    if (flavor != null) {
                        rows.add(new String[] {"flavor", flavor});
                    }
                } else if (OPTION.matcher(line).matches()) {
                    rows.add(new String[] {"option", line});
                } else if (line.startsWith("! ")) {
                    for (String part : wrap(g2, line.substring(2), w - 40)) {
                        rows.add(new String[] {"error", part});
                    }
                } else if (line.isBlank()) {
                    rows.add(new String[] {"gap", ""});
                } else {
                    for (String part : wrap(g2, line, w - 40)) {
                        rows.add(new String[] {"text", part});
                    }
                }
            }
            if (!titled && flavor != null) {
                rows.add(0, new String[] {"flavor", flavor});
            }
            int h = 26;
            for (String[] row : rows) {
                h += heightOf(row[0]);
            }
            frameBox(g2, x, y, w, h, accent);

            int cy = y + 14;
            for (String[] row : rows) {
                switch (row[0]) {
                    case "title" -> {
                        int scale = PixelFont.width(row[1], 3) <= w - 40 ? 3 : 2;
                        PixelFont.drawCentered(g2, row[1], x + w / 2, cy + 8, scale,
                                new GradientPaint(0, cy + 8, CREAM, 0, cy + 30, accent), INK);
                    }
                    case "flavor" -> {
                        g2.setFont(FLAVOR_FONT);
                        g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 230));
                        centered(g2, row[1], x + w / 2, cy + 16);
                    }
                    case "option" -> drawOption(g2, row[1], x + 20, cy + 3, w - 40, accent);
                    case "error" -> {
                        g2.setFont(TEXT_FONT.deriveFont(Font.BOLD));
                        g2.setColor(new Color(255, 110, 110));
                        g2.drawString(row[1], x + 20, cy + 16);
                    }
                    case "text" -> {
                        g2.setFont(TEXT_FONT);
                        g2.setColor(TEXT);
                        g2.drawString(row[1], x + 20, cy + 16);
                    }
                    default -> { }
                }
                cy += heightOf(row[0]);
            }
        }

        private int heightOf(String kind) {
            return switch (kind) {
                case "title" -> 42;
                case "flavor" -> 26;
                case "option" -> 31;
                case "gap" -> 10;
                default -> 21;
            };
        }

        // bingkai panel bergaya pixel: garis perunggu, sudut emas
        private void frameBox(Graphics2D g2, int x, int y, int w, int h, Color accent) {
            g2.setColor(PANEL);
            g2.fillRect(x, y, w, h);
            g2.setColor(BRONZE);
            g2.fillRect(x, y, w, 3);
            g2.fillRect(x, y + h - 3, w, 3);
            g2.fillRect(x, y, 3, h);
            g2.fillRect(x + w - 3, y, 3, h);
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 70));
            g2.drawRect(x + 6, y + 6, w - 13, h - 13);
            g2.setColor(accent);
            int[][] corners = {{x - 3, y - 3}, {x + w - 6, y - 3}, {x - 3, y + h - 6}, {x + w - 6, y + h - 6}};
            for (int[] c : corners) {
                g2.fillRect(c[0], c[1], 9, 9);
                g2.setColor(INK);
                g2.fillRect(c[0] + 3, c[1] + 3, 3, 3);
                g2.setColor(accent);
            }
        }

        // satu tombol pilihan; yang terpilih bercahaya dengan lentera kecil di kiri
        private void drawOption(Graphics2D g2, String line, int x, int y, int w, Color accent) {
            Matcher m = OPTION.matcher(line);
            if (!m.matches()) {
                return;
            }
            boolean selected = m.group(1).startsWith(">");
            String label = m.group(2) + ".  " + m.group(3);
            if (selected) {
                g2.setPaint(new GradientPaint(x, y, accent, x + w, y, new Color(accent.getRed() / 3, accent.getGreen() / 3, accent.getBlue() / 3)));
                g2.fillRect(x, y, w, 26);
                g2.setColor(CREAM);
                g2.fillRect(x, y, w, 2);
                drawLantern(g2, x + 8, y + 3);
                g2.setColor(INK);
            } else {
                g2.setColor(new Color(30, 27, 44));
                g2.fillRect(x, y, w, 26);
                g2.setColor(new Color(60, 54, 80));
                g2.fillRect(x, y + 24, w, 2);
                g2.setColor(TEXT);
            }
            g2.setFont(OPTION_FONT);
            g2.drawString(label, x + 32, y + 19);
        }

        private void drawLantern(Graphics2D g2, int x, int y) {
            g2.setColor(INK);
            g2.fillRect(x + 4, y, 6, 2);
            g2.fillRect(x + 2, y + 2, 10, 2);
            g2.fillRect(x + 2, y + 16, 10, 3);
            g2.setColor(new Color(255, 214, 110));
            g2.fillRect(x + 3, y + 4, 8, 12);
            g2.setColor(Color.WHITE);
            g2.fillRect(x + 6, y + 7, 2, 5);
        }

        private void veil(Graphics2D g2, Color c) {
            g2.setColor(c);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }

        private void centered(Graphics2D g2, String text, int cx, int baseline) {
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, cx - fm.stringWidth(text) / 2, baseline);
        }

        // pecah kalimat panjang supaya tidak keluar dari panel
        private List<String> wrap(Graphics2D g2, String line, int maxWidth) {
            FontMetrics fm = g2.getFontMetrics();
            if (fm.stringWidth(line) <= maxWidth) {
                return List.of(line);
            }
            List<String> parts = new ArrayList<>();
            StringBuilder cur = new StringBuilder();
            for (String word : line.split(" ")) {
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
