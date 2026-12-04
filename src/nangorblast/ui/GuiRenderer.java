package nangorblast.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.GradientPaint;
import java.awt.LinearGradientPaint;
import java.awt.RenderingHints;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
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

// tampilan GUI (bonus B01) pakai Swing
// semua gambar diambil dari folder assets melalui kelas Sprites, teks memakai font Press Start 2P melalui kelas GameFont
// semua digambar di kanvas logis 1280x720 lalu diskalakan ke layar dengan nearest neighbor
// thread game-loop hanya menyalin data ke Snapshot, menggambar dilakukan di thread Swing
public class GuiRenderer implements Renderer {
    private static final int W = 1280;
    private static final int H = 720;
    // tile asli 16 px diperbesar 4 kali
    private static final int CELL = 64;
    private static final int BAR_H = 64;
    private static final int MAP_W = GameMap.COLS * CELL;
    private static final int MAP_H = GameMap.ROWS * CELL;
    private static final int MAP_X = (W - MAP_W) / 2;
    private static final int MAP_Y = BAR_H + 8;

    // satu pixel latar menu (320x180) = 4 pixel layar
    private static final int SCENE = 4;

    // palet diambil dari warna sprite supaya teks dan panel serasi
    private static final Color OUTLINE = new Color(26, 10, 22);
    private static final Color INK = new Color(34, 27, 37);
    private static final Color PLUM = new Color(78, 26, 73);
    private static final Color STONE_DARK = new Color(83, 59, 65);
    private static final Color CREAM = new Color(229, 239, 239);
    private static final Color MUTED = new Color(180, 157, 126);
    private static final Color GOLD = new Color(225, 168, 69);
    private static final Color RED = new Color(195, 60, 64);

    private static final Pattern OPTION = Pattern.compile("^(> |  )(\\d+)\\. (.*)$");

    private final MenuScreen menuScreen;
    private final Sprites sprites = new Sprites();
    private final Canvas canvas = new Canvas();
    // menggambar ulang sekitar 60 kali per detik supaya gerakan mulus dan animasi tetap jalan walau game diam
    private final Timer animation = new Timer(16, e -> canvas.repaint());
    private JFrame frame;
    private volatile Snapshot snapshot =
            new Snapshot(GameState.MENU, null, List.of(), null, List.of(), 0, List.of(), null, 0, -1, '.', null);

    public GuiRenderer(MenuScreen menuScreen) {
        this.menuScreen = menuScreen;
        runOnSwing(() -> {
            frame = new JFrame("Nangor Blast");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setUndecorated(true);
            canvas.setPreferredSize(new Dimension(W, H));
            canvas.setFocusable(true);
            frame.add(canvas);
            GraphicsDevice screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
            if (screen.isFullScreenSupported()) {
                screen.setFullScreenWindow(frame);
            } else {
                frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
                frame.pack();
                frame.setVisible(true);
            }
            canvas.requestFocusInWindow();
            animation.start();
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
        List<PlayerInfo> players = new ArrayList<>();
        BossInfo boss = null;
        int enemiesLeft = 0;
        int score = -1;
        List<Actor> actors = new ArrayList<>();
        if (s == GameState.PLAYING || s == GameState.PAUSED || s == GameState.WIN || s == GameState.LOSE) {
            cells = copyMap(game);
            actors = actors(game);
            for (Player p : game.getPlayers()) {
                players.add(new PlayerInfo(p.getIndex() + 1, p.getLives(), p.getSelectedBombType().name(),
                        p.getActiveBombs(), p.getBombCapacity(), p.getBlastRange(), p.isAlive()));
            }
            EnemyManager enemies = game.getEnemyManager();
            if (enemies != null) {
                enemiesLeft = enemies.getEnemies().size();
                Boss b = enemies.getCurrentBoss();
                if (b != null) {
                    boss = new BossInfo(b instanceof Altair, b.getHealth(), b.getMaxHealth(),
                            b.getCurrentPhase(), b.isVulnerable());
                }
            }
            score = game.getScore().getValue();
        } else if (s == GameState.MAP_MAKER) {
            MapMaker maker = menuScreen.getMapMaker();
            cells = maker.getCells();
            cursor = maker.getCursor();
            brush = maker.getBrush();
            makerMessage = maker.getMessage();
        }
        snapshot = new Snapshot(s, cells, List.copyOf(actors), cursor, List.copyOf(menuScreen.getLines(game)),
                game.getTimer().getRemainingSeconds(), List.copyOf(players), boss, enemiesLeft, score,
                brush, makerMessage);
        SwingUtilities.invokeLater(canvas::repaint);
    }

    @Override
    public void close() {
        SwingUtilities.invokeLater(() -> {
            animation.stop();
            GraphicsDevice screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
            if (screen.getFullScreenWindow() == frame) {
                screen.setFullScreenWindow(null);
            }
            frame.dispose();
        });
    }

    // komponen yang menerima tombol, dipakai GuiInputHandler 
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

    // benda yang bisa bergerak (pemain, iblis, boss, bom yang bisa ditendang) tidak ditaruh di grid
    // tapi dikirim sebagai daftar Actor supaya GUI bisa menggesernya mulus dari kotak ke kotak
    // id diambil dari identitas objek, jadi GUI tahu objek mana yang berpindah
    private List<Actor> actors(Game game) {
        List<Actor> list = new ArrayList<>();
        for (Bomb b : game.getBombSystem().getBombs()) {
            if (b.isActive()) {
                list.add(actor(b, b.symbol(), b.getPosition()));
            }
        }
        EnemyManager enemies = game.getEnemyManager();
        if (enemies != null) {
            for (Enemy e : enemies.getEnemies()) {
                list.add(actor(e, 'E', e.getPosition()));
            }
            Boss boss = enemies.getCurrentBoss();
            if (boss != null) {
                // 'A' khusus GUI supaya Altair digambar beda dari Cerberus
                list.add(actor(boss, boss instanceof Altair ? 'A' : 'B', boss.getPosition()));
            }
        }
        for (Player p : game.getPlayers()) {
            if (p.isAlive() && !p.isWaitingRespawn()) {
                // '2' khusus GUI untuk pemain kedua
                list.add(actor(p, p.getIndex() == 0 ? 'P' : '2', p.getPosition()));
            }
        }
        return list;
    }

    private Actor actor(Object o, char kind, Position p) {
        return new Actor(System.identityHashCode(o), kind, p.row() - 1, p.col() - 1);
    }

    // simbol benda diam yang menimpa peta; yang ditambah belakangan menang
    // jadi peringatan dan serangan ditaruh paling akhir
    private Map<Position, Character> overlay(Game game) {
        Map<Position, Character> over = new HashMap<>();
        for (PowerUp u : game.getPowerUpSpawner().getPowerUps()) {
            if (u.isActive()) {
                over.put(u.getPosition(), u.symbol());
            }
        }
        EnemyManager enemies = game.getEnemyManager();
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
    private record Snapshot(GameState state, char[][] cells, List<Actor> actors, Position cursor, List<String> lines, int timeLeft, List<PlayerInfo> players, BossInfo boss, int enemiesLeft, int score, char brush, String makerMessage) {
    }

    private record PlayerInfo(int number, int lives, String bomb, int activeBombs, int capacity, int range, boolean alive) {
    }

    private record BossInfo(boolean altair, int health, int maxHealth, int phase, boolean vulnerable) {
    }

    // benda bergerak; row/col mulai dari 0
    private record Actor(int id, char kind, int row, int col) {
    }

    // gerakan satu actor dari posisi lama ke posisi baru, dihitung di thread Swing
    private static final class Motion {
        private double fromRow;
        private double fromCol;
        private double toRow;
        private double toCol;
        private long start;
        private long duration = 1;
        private long lastMove;
        private boolean facingLeft;

        Motion(Actor a, long now) {
            fromRow = toRow = a.row();
            fromCol = toCol = a.col();
            start = now;
            lastMove = now;
        }

        private double progress(long now) {
            return Math.min(1.0, (now - start) / (double) duration);
        }

        double row(long now) {
            return fromRow + (toRow - fromRow) * progress(now);
        }

        double col(long now) {
            return fromCol + (toCol - fromCol) * progress(now);
        }

        boolean moving(long now) {
            return progress(now) < 1.0;
        }

        // posisi baru masuk: mulai geser dari posisi sekarang; lompatan jauh (respawn) langsung dipindah
        void update(Actor a, long now) {
            if (a.row() == toRow && a.col() == toCol) {
                return;
            }
            double r = row(now);
            double c = col(now);
            if (Math.abs(a.row() - r) + Math.abs(a.col() - c) > 1.6) {
                fromRow = a.row();
                fromCol = a.col();
                duration = 1;
            } else {
                fromRow = r;
                fromCol = c;
                // lama geser mengikuti jeda antar langkah, sehingga power-up speed ikut terasa lebih cepat
                duration = Math.max(90, Math.min(300, now - lastMove));
            }
            if (a.col() != c) {
                facingLeft = a.col() < c;
            }
            toRow = a.row();
            toCol = a.col();
            start = now;
            lastMove = now;
        }
    }

    // panel tempat menggambar, berjalan di thread Swing
    private final class Canvas extends JPanel {
        private static final long serialVersionUID = 1L;
        private final transient Map<Integer, Motion> motions = new HashMap<>();

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            // nearest neighbor supaya pixel art tetap tajam waktu diperbesar
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);
            g2.setColor(Color.BLACK);
            g2.fillRect(0, 0, getWidth(), getHeight());
            double scale = Math.min(getWidth() / (double) W, getHeight() / (double) H);
            g2.translate((getWidth() - W * scale) / 2, (getHeight() - H * scale) / 2);
            g2.scale(scale, scale);
            g2.clip(new java.awt.Rectangle(0, 0, W, H));

            Snapshot snap = snapshot;
            updateMotions(snap.actors());
            switch (snap.state()) {
                case MENU -> drawMenu(g2, snap.lines());
                case PLAYING -> drawGame(g2, snap);
                case PAUSED, WIN, LOSE -> {
                    drawGame(g2, snap);
                    shade(g2, 160);
                    drawDialog(g2, snap.lines(), snap.state());
                }
                case MAP_MAKER -> drawMaker(g2, snap);
                default -> { }
            }
            g2.dispose();
        }

        private void shade(Graphics2D g2, int alpha) {
            g2.setColor(new Color(14, 8, 14, alpha));
            g2.fillRect(0, 0, W, H);
        }

        // teks pakai font Press Start 2P (GameFont), selalu huruf besar dengan garis tepi gelap
        private void text(Graphics2D g2, String s, int x, int y, int scale, Color c) {
            GameFont.draw(g2, s, x, y, scale, c, OUTLINE);
        }

        private void centered(Graphics2D g2, String s, int cx, int y, int scale, Color c) {
            GameFont.drawCentered(g2, s, cx, y, scale, c, OUTLINE);
        }

        private double seconds() {
            return System.currentTimeMillis() / 1000.0;
        }

        // menu: Benteng Hitam di bawah bulan darah

        private void drawMenu(Graphics2D g2, List<String> lines) {
            scene(g2);
            boolean main = !lines.isEmpty() && lines.get(0).contains("NANGOR BLAST");
            if (!main) {
                // halaman How to Play: adegan digelapkan supaya teks terbaca
                shade(g2, 185);
                drawPage(g2, lines);
                return;
            }
            // bayangan di belakang judul dan pilihan: sama pekatnya dengan versi awal di kiri,
            // tapi memudarnya lebih lambat supaya ujung kanannya sedikit lebih tebal
            g2.setPaint(new LinearGradientPaint(0, 0, 700, 0, new float[] {0f, 0.6f, 1f},
                new Color[] {new Color(14, 8, 14, 235), new Color(14, 8, 14, 165), new Color(14, 8, 14, 0)}));
            g2.fillRect(0, 0, 700, H);

            text(g2, "NANGOR", 72, 70, 10, CREAM);
            text(g2, "BLAST", 72, 160, 10, RED);
            int y = 300;
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                Matcher m = OPTION.matcher(line);
                if (m.matches()) {
                    option(g2, m.group(3), m.group(1).startsWith(">"), 64, y, 470);
                    y += 50;
                } else if (line.startsWith("!") || line.startsWith("The custom map")) {
                    text(g2, line.replaceFirst("^! ", ""), 80, y + 4, 2, RED);
                    y += 30;
                }
            }
        }

        // urutan lapisan: langit+benteng, naga, lava, tebing depan, sedikit bara api
        private void scene(Graphics2D g2) {
            double t = seconds();
            sprites.draw(g2, sprites.get("scenes/menu_bg"), 0, 0, W, H);
            // naga iblis bertengger di menara tengah, sayapnya bergerak pelan
            sprites.draw(g2, sprites.anim("scenes/dragon_f", 6, 5), 189 * SCENE, (10 + Math.sin(t * 1.5) * 1.5) * SCENE, SCENE);
            // sungai lava, tiap kotak beda fase supaya tidak serempak
            for (int i = 0; i < 17; i++) {
                sprites.draw(g2, sprites.anim("scenes/lava_f", 3, 3, i), i * 20 * SCENE, 160 * SCENE, SCENE);
            }
            sprites.draw(g2, sprites.get("scenes/menu_fg"), 0, 0, W, H);
            embers(g2, t);
        }

        // bara api naik dari lava; posisinya dihitung dari waktu jadi tidak perlu menyimpan partikel
        private void embers(Graphics2D g2, double t) {
            for (int i = 0; i < 8; i++) {
                double speed = 0.08 + (i * 37 % 10) / 100.0;
                double life = (t * speed + i * 0.137) % 1.0;
                double x = 160 + (i * 97 % 160) + Math.sin(t + i) * 4;
                double y = 166 - life * 120;
                g2.setColor(life < 0.6 ? GOLD : RED);
                g2.fillRect((int) (x * SCENE), (int) (y * SCENE), SCENE, SCENE);
            }
        }

        // pilihan menu: yang terpilih diberi bilah gelap dengan tanda merah dan teks emas
        private void option(Graphics2D g2, String label, boolean selected, int x, int y, int w) {
            // yang terpilih diberi bilah ungu dengan tanda merah dan teks emas
            if (selected) {
                g2.setColor(new Color(78, 26, 73, 210));
                g2.fillRect(x, y - 10, w, 42);
                g2.setColor(RED);
                g2.fillRect(x, y - 10, 6, 42);
                text(g2, ">", x + 18, y, 3, GOLD);
            }
            text(g2, label, x + 44, y, 3, selected ? GOLD : CREAM);
        }

        // halaman teks (cara bermain): judul besar lalu baris-baris kecil
        // halaman How to Play: teks di panel kiri, daftar gambar benda penting di panel kanan
        private void drawPage(Graphics2D g2, List<String> lines) {
            panel(g2, 40, 40, 756, 640);
            panel(g2, 816, 40, 424, 640);
            int y = 72;
            for (String line : lines) {
                if (line.startsWith("===")) {
                    text(g2, line.replace("=", "").trim(), 80, y, 5, GOLD);
                    y += 64;
                } else if (line.isBlank()) {
                    y += 12;
                } else {
                    boolean error = line.startsWith("!");
                    boolean back = line.startsWith("b:");
                    text(g2, line.replaceFirst("^! ", ""), 80, back ? 640 : y, 2, error ? RED : (back ? MUTED : CREAM));
                    if (!back) {
                        y += 30;
                    }
                }
            }
            text(g2, "LEGEND", 848, 72, 4, GOLD);
            String[][] legend = {
                {"player/wizard_idle_anim_f0", "PLAYER 1"}, {"player/knight_idle_anim_f0", "PLAYER 2"},
                {"enemy/chort_idle_anim_f0", "DEMON"}, {"enemy/cerberus_idle_anim_f0", "CERBERUS"},
                {"enemy/altair_idle_anim_f0", "ALTAIR"}, {"tiles/crate", "CRATE"},
                {"tiles/switch_off", "SWITCH"}, {"tiles/gate_closed", "GATE"},
                {"tiles/laser_on", "LASER"}, {"tiles/exit", "EXIT"},
                {"item/powerup_bomb", "+1 BOMB"}, {"item/powerup_fire", "+1 FIRE"},
                {"item/powerup_speed", "SPEED"}, {"item/powerup_remote", "REMOTE"},
                {"ui/heart_full", "+1 LIFE"},
            };
            for (int i = 0; i < legend.length; i++) {
                int col = i / 8;
                int row = i % 8;
                int lx = 848 + col * 196;
                int ly = 136 + row * 66;
                g2.setColor(new Color(34, 27, 37));
                g2.fillRect(lx, ly, 48, 48);
                sprites.drawStanding(g2, sprites.get(legend[i][0]), lx, ly, 48, legend[i][0].contains("demon") || legend[i][0].contains("altair") ? 1 : 0.85);
                text(g2, legend[i][1], lx + 58, ly + 16, 2, CREAM);
            }
        }

        // panel gelap dengan bingkai ungu tipis, dipakai halaman How to Play dan dialog
        private void panel(Graphics2D g2, int x, int y, int w, int h) {
            g2.setColor(new Color(14, 8, 14, 215));
            g2.fillRect(x, y, w, h);
            g2.setColor(PLUM);
            g2.drawRect(x, y, w - 1, h - 1);
            g2.drawRect(x + 3, y + 3, w - 7, h - 7);
            g2.setColor(RED);
            for (int[] c : new int[][] {{x, y}, {x + w - 8, y}, {x, y + h - 8}, {x + w - 8, y + h - 8}}) {
                g2.fillRect(c[0], c[1], 8, 8);
            }
        }

        // layar permainan: ruang bawah benteng

        private void drawGame(Graphics2D g2, Snapshot snap) {
            arena(g2);
            board(g2, snap.cells(), snap.actors());
            bar(g2);

            List<PlayerInfo> players = snap.players();
            if (!players.isEmpty()) {
                playerStatus(g2, players.get(0), 16);
            }
            // skor dengan ikon koin
            String score = String.valueOf(Math.max(0, snap.score()));
            int sw = GameFont.width(g2, score, 2);
            sprites.draw(g2, sprites.get("ui/score_gold"), 534 - sw - 44, 16, 4);
            text(g2, score, 534 - sw, 24, 2, GOLD);
            // waktu
            int t = Math.max(0, snap.timeLeft());
            String time = String.format("%d:%02d", t / 60, t % 60);
            centered(g2, time, W / 2, 14, 5, t <= 30 ? RED : CREAM);
            // boss dan iblis tersisa
            bossStatus(g2, snap.boss(), 740);
            sprites.draw(g2, sprites.anim("enemy/chort_idle_anim_f", 4, 6), 892, 8, 32, 46);
            text(g2, "x" + snap.enemiesLeft(), 928, 24, 2, CREAM);
            if (players.size() > 1) {
                playerStatus(g2, players.get(1), W - 262);
            }
        }

        // di luar papan
        private void arena(Graphics2D g2) {
            g2.setColor(OUTLINE);
            g2.fillRect(0, 0, W, H);
        }

        private void bar(Graphics2D g2) {
            g2.setColor(INK);
            g2.fillRect(0, 0, W, BAR_H);
            g2.setColor(OUTLINE);
            g2.fillRect(0, BAR_H - 4, W, 4);
            g2.setColor(PLUM);
            g2.fillRect(0, BAR_H - 6, W, 2);
        }

        // status pemain: sosok, hati dan nyawa, bom terpilih dengan bom aktif/kapasitas, api dengan range
        private void playerStatus(Graphics2D g2, PlayerInfo p, int x) {
            String who = p.number() == 1 ? "player/wizard_idle_anim_f" : "player/knight_idle_anim_f";
            sprites.draw(g2, sprites.anim(who, 4, 6), x + 4, 4, 32, 56);
            sprites.draw(g2, sprites.get(p.alive() ? "ui/heart_full" : "ui/heart_empty"), x + 46, 18, 3);
            text(g2, String.valueOf(p.lives()), x + 88, 24, 2, CREAM);
            sprites.draw(g2, sprites.get(bombSprite(p.bomb()) + "0"), x + 108, 14, 36, 36);
            text(g2, p.activeBombs() + "/" + p.capacity(), x + 144, 24, 2, CREAM);
            sprites.draw(g2, sprites.get("ui/flame"), x + 198, 16, 32, 32);
            text(g2, String.valueOf(p.range()), x + 228, 24, 2, CREAM);
        }

        private String bombSprite(String type) {
            return switch (type) {
                case "PUMPED" -> "item/bomb_pumped_f";
                case "REMOTE" -> "item/bomb_remote_f";
                default -> "item/bomb_normal_f";
            };
        }

        // boss: wajah iblis besar, health berupa kotak-kotak, fase, dan kotak emas saat bisa diserang
        private void bossStatus(Graphics2D g2, BossInfo boss, int x) {
            String face = boss != null && boss.altair() ? "enemy/altair_idle_anim_f" : "enemy/cerberus_idle_anim_f";
            sprites.draw(g2, sprites.anim(face, 4, 6), x, 8, 40, 45);
            if (boss == null) {
                text(g2, "ASLEEP", x + 50, 22, 2, MUTED);
                return;
            }
            for (int i = 0; i < boss.maxHealth(); i++) {
                g2.setColor(OUTLINE);
                g2.fillRect(x + 50 + i * 22, 14, 18, 16);
                g2.setColor(i < boss.health() ? (boss.vulnerable() ? GOLD : RED) : STONE_DARK);
                g2.fillRect(x + 52 + i * 22, 16, 14, 12);
            }
            text(g2, "PHASE " + boss.phase() + (boss.vulnerable() ? " !" : ""), x + 50, 38, 1,
                    boss.vulnerable() ? GOLD : MUTED);
        }

        // papan permainan

        private void board(Graphics2D g2, char[][] cells, List<Actor> actors) {
            boolean gateOpen = false;
            for (char[] row : cells) {
                for (char ch : row) {
                    gateOpen |= ch == 'g';
                }
            }
            // lapis 1: lantai dan benda datar
            // lapis 2: benda berdiri (urut dari atas ke bawah supaya tumpukannya benar)
            for (int r = 0; r < cells.length; r++) {
                for (int c = 0; c < cells[r].length; c++) {
                    ground(g2, cells[r][c], MAP_X + c * CELL, MAP_Y + r * CELL, r, c, gateOpen);
                }
            }
            for (int r = 0; r < cells.length; r++) {
                for (int c = 0; c < cells[r].length; c++) {
                    double x = MAP_X + c * CELL;
                    double y = MAP_Y + r * CELL;
                    if (cells[r][c] == '#') {
                        // lantai tepat di bawah tembok diberi bayangan 
                        if (r + 1 < cells.length && cells[r + 1][c] != '#') {
                            g2.setColor(new Color(14, 8, 14, 120));
                            g2.fillRect((int) x, (int) y + CELL, CELL, 10);
                        }
                    }
                    if (cells[r][c] != '*') {
                        standing(g2, cells[r][c], x, y, r, c);
                    }
                }
                // actor yang sedang berada di baris ini digambar setelah benda di baris yang sama
                long now = System.currentTimeMillis();
                for (Actor a : actors) {
                    Motion m = motions.get(a.id());
                    if (m != null && (int) Math.floor(m.row(now) + 0.5) == r) {
                        drawActor(g2, a, m, now);
                    }
                }
            }
            // ledakan paling atas
            for (int r = 0; r < cells.length; r++) {
                for (int c = 0; c < cells[r].length; c++) {
                    if (cells[r][c] == '*') {
                        standing(g2, '*', MAP_X + c * CELL, MAP_Y + r * CELL, r, c);
                    }
                }
            }
        }

        // perbarui gerakan semua actor
        // yang sudah hilang (mati, bom meledak) dibuang
        private void updateMotions(List<Actor> actors) {
            long now = System.currentTimeMillis();
            java.util.Set<Integer> alive = new java.util.HashSet<>();
            for (Actor a : actors) {
                alive.add(a.id());
                Motion m = motions.get(a.id());
                if (m == null) {
                    motions.put(a.id(), new Motion(a, now));
                } else {
                    m.update(a, now);
                }
            }
            motions.keySet().retainAll(alive);
        }

        // pemain dan iblis memakai animasi lari saat bergerak dan menghadap ke arah jalannya
        private void drawActor(Graphics2D g2, Actor a, Motion m, long now) {
            double x = MAP_X + m.col(now) * CELL;
            double y = MAP_Y + m.row(now) * CELL;
            String state = m.moving(now) ? "run" : "idle";
            boolean flip = m.facingLeft;
            int off = a.id() & 7;
            switch (a.kind()) {
                case 'P' -> sprites.drawStanding(g2, sprites.anim("player/wizard_" + state + "_anim_f", 4, 8), x, y, CELL, 1, flip);
                case '2' -> sprites.drawStanding(g2, sprites.anim("player/knight_" + state + "_anim_f", 4, 8), x, y, CELL, 1, flip);
                case 'E' -> sprites.drawStanding(g2, sprites.anim(demon(a.id()) + state + "_anim_f", 4, 8, off), x, y, CELL, 1, flip);
                case 'B' -> sprites.drawStanding(g2, sprites.anim("enemy/cerberus_" + state + "_anim_f", 4, 8), x, y, CELL, 1.5, flip);
                case 'A' -> sprites.drawStanding(g2, sprites.anim("enemy/altair_" + state + "_anim_f", 4, 8), x, y, CELL, 1.5, flip);
                default -> standing(g2, a.kind(), x, y, a.row(), a.col());
            }
        }

        private String floorTile(int r, int c) {
            return "tiles/floor";
        }

        private void ground(Graphics2D g2, char ch, double x, double y, int r, int c, boolean gateOpen) {
            if (ch == '#') {
                sprites.draw(g2, sprites.get("tiles/wall"), x, y, CELL, CELL);
                return;
            }
            sprites.draw(g2, sprites.get(floorTile(r, c)), x, y, CELL, CELL);
            // lantai sedikit digelapkan supaya tembok lebih menonjol
            g2.setColor(new Color(14, 8, 14, 70));
            g2.fillRect((int) x, (int) y, CELL, CELL);
            switch (ch) {
                case 'X' -> sprites.draw(g2, sprites.get("tiles/exit"), x, y, CELL, CELL);
                case 'S' -> sprites.draw(g2, sprites.get(gateOpen ? "tiles/switch_on" : "tiles/switch_off"), x, y, CELL, CELL);
                case 'G' -> sprites.draw(g2, sprites.get("tiles/gate_closed"), x, y, CELL, CELL);
                case 'g' -> sprites.draw(g2, sprites.get("tiles/gate_open"), x, y, CELL, CELL);
                case 'L' -> sprites.draw(g2, sprites.get("tiles/laser_on"), x, y, CELL, CELL);
                case 'l' -> sprites.draw(g2, sprites.get("tiles/laser_off"), x, y, CELL, CELL);
                case '!' -> {
                    g2.setColor(new Color(195, 60, 64, 70 + (int) (40 * Math.sin(seconds() * 10))));
                    g2.fillRect((int) x, (int) y, CELL, CELL);
                    sprites.draw(g2, sprites.get("tiles/warning"), x, y, CELL, CELL);
                }
                case ':' -> {
                    g2.setColor(GOLD);
                    g2.fillRect((int) (x + CELL / 2 - 5), (int) (y + CELL / 2 - 5), 10, 10);
                }
                default -> { }
            }
        }

        private void standing(Graphics2D g2, char ch, double x, double y, int r, int c) {
            int off = r * 3 + c;
            switch (ch) {
                case 'D' -> sprites.drawStanding(g2, sprites.get("tiles/crate"), x, y, CELL, 1);
                case 'o' -> sprites.drawStanding(g2, sprites.anim("item/bomb_normal_f", 3, 6, off), x, y, CELL, 1);
                case 'O' -> sprites.drawStanding(g2, sprites.anim("item/bomb_pumped_f", 3, 6, off), x, y, CELL, 1.2);
                case 'R' -> sprites.drawStanding(g2, sprites.anim("item/bomb_remote_f", 3, 6, off), x, y, CELL, 1);
                case '+' -> item(g2, "item/powerup_bomb", x, y, off);
                case 'f' -> item(g2, "item/powerup_fire", x, y, off);
                case 's' -> item(g2, "item/powerup_speed", x, y, off);
                case 'r' -> item(g2, "item/powerup_remote", x, y, off);
                case 'h' -> item(g2, "ui/heart_full", x, y, off);
                case '*' -> {
                    // ledakan: lingkaran putih lalu oranye bergantian, sedikit lebih besar dari kotak
                    String f = (System.currentTimeMillis() / 90 + off) % 2 == 0 ? "item/explosion_f0" : "item/explosion_f1";
                    sprites.draw(g2, sprites.get(f), x - 6, y - 6, CELL + 12, CELL + 12);
                }
                default -> { }
            }
        }

        // tiga jenis iblis kecil; jenisnya tetap untuk satu iblis karena dipilih dari id-nya
        private String demon(int id) {
            return switch (Math.floorMod(id, 3)) {
                case 0 -> "enemy/chort_";
                case 1 -> "enemy/imp_";
                default -> "enemy/wogol_";
            };
        }

        // power-up mengambang naik turun pelan
        private void item(Graphics2D g2, String name, double x, double y, int off) {
            double bob = Math.sin(seconds() * 4 + off) * 3;
            sprites.draw(g2, sprites.get(name), x + 8, y + 6 + bob, CELL - 16, CELL - 16);
        }

        // pause, menang, kalah

        // dialog pause / menang / kalah
        private void drawDialog(Graphics2D g2, List<String> lines, GameState state) {
            int w = 640;
            int h = 420;
            int x = W / 2 - w / 2;
            int y = 150;
            panel(g2, x, y, w, h);
            double t = seconds();
            Color titleColor = GOLD;
            switch (state) {
                case WIN -> {
                    // tumpukan emas dan peti harta di kiri-kanan judul
                    sprites.draw(g2, sprites.get("ui/gold_pile"), x + 28, y + 40, 2);
                    sprites.draw(g2, sprites.anim("ui/chest_f", 3, 3), x + w - 88, y + 30, 4);
                }
                case LOSE -> {
                    titleColor = RED;
                    sprites.draw(g2, sprites.get("ui/skull"), x + 40, y + 34, 4);
                    sprites.draw(g2, sprites.anim("ui/ghost_f", 4, 6), x + w - 100, y + 26 + Math.sin(t * 2) * 4, 4);
                }
                default -> {
                    // pause: penyihir dan ksatria beristirahat
                    sprites.draw(g2, sprites.anim("player/wizard_idle_anim_f", 4, 4), x + 36, y + 20, 3);
                    sprites.draw(g2, sprites.anim("player/knight_idle_anim_f", 4, 4), x + w - 84, y + 20, 3);
                }
            }
            int oy = y + 200;
            for (String line : lines) {
                Matcher m = OPTION.matcher(line);
                if (m.matches()) {
                    option(g2, m.group(3), m.group(1).startsWith(">"), x + 60, oy, w - 120);
                    oy += 52;
                } else if (line.startsWith("===")) {
                    String title = line.replace("=", "").trim();
                    centered(g2, title, W / 2, y + 44, GameFont.width(g2, title, 6) > w - 220 ? 4 : 6, titleColor);
                } else if (!line.isBlank()) {
                    centered(g2, line.replaceFirst("^! ", ""), W / 2, y + 130, 3,
                            line.startsWith("!") ? RED : CREAM);
                }
            }
        }

        // Map Maker: papan rancangan cerah (Kenney)

        private void drawMaker(Graphics2D g2, Snapshot snap) {
            // meja kerja: kayu gelap dengan papan rancangan di tengah
            g2.setColor(new Color(58, 40, 36));
            g2.fillRect(0, 0, W, H);
            g2.setColor(new Color(72, 50, 42));
            for (int yy = BAR_H; yy < H; yy += 24) {
                g2.fillRect(0, yy, W, 2);
            }
            g2.setColor(OUTLINE);
            g2.fillRect(MAP_X - 10, MAP_Y - 10, MAP_W + 20, MAP_H + 20);
            char[][] cells = snap.cells();
            for (int r = 0; r < cells.length; r++) {
                for (int c = 0; c < cells[r].length; c++) {
                    forgeCell(g2, cells[r][c], MAP_X + c * CELL, MAP_Y + r * CELL, r, c, CELL);
                }
            }
            if (snap.cursor() != null) {
                double x = MAP_X + (snap.cursor().col() - 1) * CELL;
                double y = MAP_Y + (snap.cursor().row() - 1) * CELL;
                sprites.draw(g2, sprites.get("ui/cursor"), x - 8, y - 8, CELL + 16, CELL + 16);
            }
            bar(g2);
            char[] brushes = {'.', '#', 'D', 'P', 'E', 'B', 'X', 'S', 'G', 'L'};
            for (int i = 0; i < brushes.length; i++) {
                int bx = 16 + i * 44;
                forgeCell(g2, brushes[i], bx, 14, 1, 1, 36);
                if (brushes[i] == snap.brush()) {
                    g2.setColor(GOLD);
                    g2.fillRect(bx - 3, 52, 42, 4);
                }
            }
            int tx = 470;
            if (snap.makerMessage() != null) {
                List<String> parts = wrap(snap.makerMessage(), (W - tx - 16) / 16);
                text(g2, parts.get(0), tx, 12, 2, CREAM);
                if (parts.size() > 1) {
                    text(g2, parts.get(1), tx, 34, 2, CREAM);
                }
            } else {
                text(g2, "WASD MOVE  SPACE PLACE  E BRUSH  F SAVE", tx, 12, 2, MUTED);
                text(g2, "R ROUTE  P SAVE + PLAY  ESC LEAVE", tx, 34, 2, MUTED);
            }
        }

        // satu kotak di papan rancangan
        private void forgeCell(Graphics2D g2, char ch, double x, double y, int r, int c, double size) {
            if (ch == '#') {
                sprites.draw(g2, sprites.get("forge/tile_0040"), x, y, size, size);
                return;
            }
            int seed = (r * 7 + c * 13) % 11;
            sprites.draw(g2, sprites.get(seed == 0 ? "forge/tile_0049" : (seed == 5 ? "forge/tile_0042" : "forge/tile_0048")), x, y, size, size);
            String top = switch (ch) {
                case 'D' -> "forge/tile_0063";
                case 'X' -> "forge/tile_0045";
                case 'S' -> "forge/tile_0031";
                case 'G' -> "forge/tile_0068";
                case 'L', 'l' -> "forge/tile_0029";
                case 'P' -> "forge/tile_0084";
                case 'E' -> "forge/tile_0110";
                case 'B' -> "forge/tile_0109";
                default -> null;
            };
            if (top != null) {
                sprites.draw(g2, sprites.get(top), x, y, size, size);
            }
            if (ch == ':') {
                g2.setColor(RED);
                g2.fillRect((int) (x + size / 2 - 5), (int) (y + size / 2 - 5), 10, 10);
            }
        }

        // pecah teks per kata supaya muat dalam jumlah huruf tertentu
        private List<String> wrap(String s, int maxChars) {
            List<String> out = new ArrayList<>();
            StringBuilder line = new StringBuilder();
            for (String word : s.split(" ")) {
                if (line.length() + word.length() + 1 > maxChars && line.length() > 0) {
                    out.add(line.toString());
                    line = new StringBuilder();
                }
                if (line.length() > 0) {
                    line.append(' ');
                }
                line.append(word);
            }
            out.add(line.toString());
            return out;
        }
    }
}