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
import nangorblast.engine.Game;
import nangorblast.world.Block;
import nangorblast.world.GameMap;
import nangorblast.world.Tile;

// menggambar game di terminal lewat Lanterna: peta, HUD, dan layar menu
public class TerminalRenderer implements Renderer {
    private static final Logger log = LoggerFactory.getLogger(TerminalRenderer.class);

    private final Screen screen;
    private final MenuScreen menuScreen;
    // nanti: mapMaker (B03)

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
        // nanti: layar MAP_MAKER (B03)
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

    private int drawHud(TextGraphics g, Game game, int row) {
        StringBuilder hud = new StringBuilder();
        hud.append("Waktu: ").append(game.getTimer().getRemainingSeconds()).append(" s");
        // nanti: skor dari game.getScore() (Jevon)
        g.putString(0, row++, hud.toString());
        // nanti: nyawa dan jenis bomb terpilih tiap pemain dari game.getPlayers() (Jevon)
        return row;
    }

    // simbol benda yang menimpa peta; yang ditambah belakangan menang
    private Map<Position, Character> overlay(Game game) {
        Map<Position, Character> over = new HashMap<>();
        // nanti: power-up dari game.getPowerUpSpawner() (Jevon)
        // nanti: bomb dan ledakan '*' dari game.getBombSystem() (Jevon)
        // nanti: musuh 'E' dan boss 'B' dari game.getEnemyManager() (Farrel)
        // nanti: pemain 'P' dari game.getPlayers() (Jevon)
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