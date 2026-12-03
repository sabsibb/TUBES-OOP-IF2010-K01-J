package nangorblast.ui;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import nangorblast.core.GameState;
import nangorblast.core.Position;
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

// menggambar game di terminal lewat Lanterna: peta, HUD, dan layar menu
public class TerminalRenderer implements Renderer {
    private static final Logger log = LoggerFactory.getLogger(TerminalRenderer.class);

    private final Screen screen;
    private final MenuScreen menuScreen;

    public TerminalRenderer(Screen screen, MenuScreen menu) {
        this.screen = screen;
        this.menuScreen = menu;
    }

    @Override
    public void render(Game game) {
        screen.clear();
        TextGraphics g = screen.newTextGraphics();
        int row = 0;
        GameState s = game.getGameState();
        if (s == GameState.PLAYING || s == GameState.PAUSED || s == GameState.WIN || s == GameState.LOSE) {
            row = drawMap(g, game, row);
            row = drawHud(g, game, row + 1);
            row++;
        }
        if (s == GameState.MAP_MAKER) {
            row = drawMapMaker(g, row) + 1;
        }
        for (String line : menuScreen.getLines(game)) {
            g.putString(0, row++, line);
        }
        try {
            screen.refresh();
        } catch (IOException e) {
            log.error("gagal menggambar ke terminal", e);
        }
    }

    @Override
    public void close() {
        try {
            screen.stopScreen();
        } catch (IOException e) {
            log.warn("gagal menutup terminal", e);
        }
    }

    private int drawMap(TextGraphics g, Game game, int top) {
        GameMap map = game.getCurrentMap();
        Map<Position, Character> over = overlay(game);
        for (int r = 1; r <= GameMap.ROWS; r++) {
            StringBuilder line = new StringBuilder();
            for (int c = 1; c <= GameMap.COLS; c++) {
                Position p = new Position(r, c);
                line.append(over.getOrDefault(p, symbolAt(map, p))).append(' ');
            }
            g.putString(0, top + r - 1, line.toString());
        }
        return top + GameMap.ROWS;
    }

    // peta yang sedang diedit; petak di bawah kursor diberi kurung [ ]
    private int drawMapMaker(TextGraphics g, int top) {
        MapMaker maker = menuScreen.getMapMaker();
        char[][] cells = maker.getCells();
        Position cursor = maker.getCursor();
        for (int r = 0; r < cells.length; r++) {
            StringBuilder line = new StringBuilder();
            for (int c = 0; c < cells[r].length; c++) {
                boolean here = cursor.row() == r + 1 && cursor.col() == c + 1;
                line.append(here ? '[' : ' ').append(cells[r][c]).append(here ? ']' : ' ');
            }
            g.putString(0, top + r, line.toString());
        }
        return top + cells.length;
    }

    // HUD di bawah peta: waktu, skor, musuh tersisa, tiap pemain, lalu boss yang sedang aktif
    private int drawHud(TextGraphics g, Game game, int row) {
        EnemyManager enemies = game.getEnemyManager();
        int enemiesLeft = (enemies == null) ? 0 : enemies.getEnemies().size();
        g.putString(0, row++, "Time left: " + game.getTimer().getRemainingSeconds() + " s"
                + "   Score: " + game.getScore().getValue()
                + "   Waiters left: " + enemiesLeft);
        for (Player p : game.getPlayers()) {
            g.putString(0, row++, playerLine(p));
        }
        Boss boss = (enemies == null) ? null : enemies.getCurrentBoss();
        if (boss != null) {
            g.putString(0, row++, bossLine(boss));
        }
        return row;
    }

    // contoh: P1  lives 3/5  bomb NORMAL  bombs 0/1  range 1  remote: no
    private String playerLine(Player p) {
        String status = !p.isAlive() ? "  (out)" : (p.isWaitingRespawn() ? "  (respawning)" : "");
        return "P" + (p.getIndex() + 1)
                + "  lives " + p.getLives() + "/" + Player.MAX_LIVES
                + "  bomb " + p.getSelectedBombType()
                + "  bombs " + p.getActiveBombs() + "/" + p.getBombCapacity()
                + "  range " + p.getBlastRange()
                + "  remote: " + (p.hasRemoteDetonator() ? "yes" : "no")
                + status;
    }

    // contoh: Boss Cerberus  HP 3/4  phase 1  VULNERABLE
    private String bossLine(Boss boss) {
        return "Boss " + boss.getClass().getSimpleName()
                + "  HP " + boss.getHealth() + "/" + boss.getMaxHealth()
                + "  phase " + boss.getCurrentPhase()
                + (boss.isVulnerable() ? "  VULNERABLE" : "");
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
                over.put(boss.getPosition(), 'B');
            }
        }
        for (Player p : game.getPlayers()) {
            if (p.isAlive() && !p.isWaitingRespawn()) {
                over.put(p.getPosition(), p.symbol());
            }
        }
        for (Position p : game.getBombSystem().getExplosionTiles()) {
            over.put(p, '*');
        }
        if (enemies != null) {
            // area serangan boss yang sedang aktif
            for (Position p : enemies.getAttackTiles()) {
                over.put(p, '*');
            }
            // peringatan serangan boss dan laser yang akan menyala
            for (Position p : enemies.getWarningTiles()) {
                over.put(p, '!');
            }
        }
        return over;
    }

    // simbol dasar satu tile: block aktif di atas, kalau tidak ada pakai simbol tile
    private char symbolAt(GameMap map, Position p) {
        Block b = map.getBlock(p);
        if (b != null && b.isActive()) {
            return b.symbol();
        }
        Tile t = map.getTile(p);
        return (t == null) ? ' ' : t.symbol();
    }
}