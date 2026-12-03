package nangorblast.ui;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.engine.KeyMap;
import nangorblast.world.GameMap;
import nangorblast.world.InvalidMapException;
import nangorblast.world.MapLoader;
import nangorblast.world.MapValidator;
import nangorblast.world.MapValidator.Route;

// editor peta (bonus B03); peta disimpan hanya kalau lolos MapValidator
// setelah disimpan, rute tercepat ke exit dan ke boss ditampilkan untuk pembuat peta (bonus kreativitas)
public class MapMaker {
    private static final Logger log = LoggerFactory.getLogger(MapMaker.class);
    private static final String TEMPLATE_PATH = "config/maps/black_fortress.txt";
    private static final char[] BRUSHES = {'.', '#', 'D', 'P', 'E', 'B', 'X', 'S', 'G', 'L'};
    private static final char ROUTE_MARK = ':';

    private final char[][] cells = new char[GameMap.ROWS][GameMap.COLS];
    private final MapLoader loader;
    private final MapValidator validator = new MapValidator();
    private Position cursor = new Position(1, 1);
    private int brushIndex = 1;
    private String path;
    private String message;
    // hasil analisis rute; kosong selama peta belum disimpan atau sesudah diubah
    private Route exitRoute;
    private Route bossRoute;
    private boolean showBossRoute;

    public MapMaker(MapLoader loader) {
        this.loader = loader;
    }

    // buka peta buatan sebelumnya; kalau belum ada, mulai dari peta Black Fortress
    public void open(String path) {
        this.path = path;
        cursor = new Position(1, 1);
        clearRoutes();
        if (readInto(path)) {
            message = "Opened " + path;
        } else if (readInto(TEMPLATE_PATH)) {
            message = "A fresh branch, copied from The Black Fortress.";
        } else {
            fillEmpty();
            message = "An empty branch, ready for decorating.";
        }
    }

    public MenuAction handleKey(char key) {
        if (key == 'w' || key == KeyMap.ARROW_UP) {
            moveCursor(Direction.UP);
        } else if (key == 's' || key == KeyMap.ARROW_DOWN) {
            moveCursor(Direction.DOWN);
        } else if (key == 'a' || key == KeyMap.ARROW_LEFT) {
            moveCursor(Direction.LEFT);
        } else if (key == 'd' || key == KeyMap.ARROW_RIGHT) {
            moveCursor(Direction.RIGHT);
        } else if (key == ' ' || key == KeyMap.ENTER) {
            paint();
        } else if (key == 'e') {
            nextBrush();
        } else if (key == 'f') {
            save(path);
        } else if (key == 'r') {
            toggleRoute();
        } else if (key == 'p') {
            if (save(path)) {
                return MenuAction.PLAY_CUSTOM_MAP;
            }
        } else if (key == KeyMap.ESC) {
            return MenuAction.CLOSE_MAP_MAKER;
        } else {
            message = "That key does nothing in the new branch.";
        }
        return MenuAction.NONE;
    }

    // salinan isi peta, supaya renderer tidak mengubah data editor
    // lantai yang dilewati rute yang sedang ditampilkan ditandai ':' (hanya di salinan, tidak ikut disimpan)
    public char[][] getCells() {
        char[][] copy = new char[GameMap.ROWS][];
        for (int r = 0; r < GameMap.ROWS; r++) {
            copy[r] = cells[r].clone();
        }
        Route shown = showBossRoute ? bossRoute : exitRoute;
        if (shown != null) {
            for (Position p : shown.path()) {
                if (copy[p.row() - 1][p.col() - 1] == '.') {
                    copy[p.row() - 1][p.col() - 1] = ROUTE_MARK;
                }
            }
        }
        return copy;
    }

    public Position getCursor() {
        return cursor;
    }

    public char getBrush() {
        return BRUSHES[brushIndex];
    }

    public String getMessage() {
        return message;
    }

    private void moveCursor(Direction d) {
        Position next = cursor.step(d);
        if (next.row() >= 1 && next.row() <= GameMap.ROWS && next.col() >= 1 && next.col() <= GameMap.COLS) {
            cursor = next;
        }
    }

    private void nextBrush() {
        brushIndex = (brushIndex + 1) % BRUSHES.length;
        message = "Brush: " + getBrush();
    }

    // P, B, dan X cuma boleh satu, jadi yang lama dihapus dulu
    private void paint() {
        char brush = getBrush();
        if (brush == 'P' || brush == 'B' || brush == 'X') {
            for (char[] row : cells) {
                for (int c = 0; c < row.length; c++) {
                    if (row[c] == brush) {
                        row[c] = '.';
                    }
                }
            }
        }
        cells[cursor.row() - 1][cursor.col() - 1] = brush;
        clearRoutes(); // peta berubah, rute lama tidak berlaku lagi
        message = null;
    }

    private boolean save(String target) {
        List<String> lines = toLines();
        GameMap map;
        try {
            map = loader.parse(lines);
        } catch (InvalidMapException e) {
            clearRoutes();
            message = "Health inspection failed: " + e.getMessage();
            return false;
        }
        try {
            Path file = Path.of(target);
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.error("peta gagal disimpan ke {}", target, e);
            message = "Failed to save the file: " + e.getMessage();
            return false;
        }
        log.info("peta buatan disimpan ke {}", target);
        analyzeRoutes(map);
        return true;
    }

    // analisis rute: pakai Dijkstra berlapis waktu yang sama dengan validator
    private void analyzeRoutes(GameMap map) {
        exitRoute = validator.bestRoute(map, map.getExit()).orElse(null);
        bossRoute = validator.bestRoute(map, map.getBossSpawn()).orElse(null);
        showBossRoute = false;
        message = "Saved. " + describe("exit", Optional.ofNullable(exitRoute)) + " Press r for the boss route.";
    }

    // r: ganti rute yang ditandai di peta, exit atau boss
    private void toggleRoute() {
        if (exitRoute == null && bossRoute == null) {
            message = "Save the map first (f) to see its fastest route.";
            return;
        }
        showBossRoute = !showBossRoute;
        message = showBossRoute
                ? describe("boss", Optional.ofNullable(bossRoute))
                : describe("exit", Optional.ofNullable(exitRoute));
    }

    // ringkasan rute: jumlah langkah, estimasi waktu, nyawa hilang, bom, dan injakan Switch
    private String describe(String target, Optional<Route> route) {
        return route.map(r -> String.format(Locale.ROOT,
                "Fastest route to the %s (:): %d steps, %.2f s, %d lives lost, %d bombs, switch x%d.",
                target, r.path().size() - 1, r.seconds(), r.livesLost(), r.bombsUsed(), r.switchPresses()))
                .orElse("No route to the " + target + ".");
    }

    private void clearRoutes() {
        exitRoute = null;
        bossRoute = null;
        showBossRoute = false;
    }

    private boolean readInto(String file) {
        List<String> lines;
        try {
            lines = Files.readAllLines(Path.of(file), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return false;
        }
        if (lines.size() < GameMap.ROWS) {
            return false;
        }
        for (int r = 0; r < GameMap.ROWS; r++) {
            String line = lines.get(r).stripTrailing();
            if (line.length() != GameMap.COLS) {
                return false;
            }
            cells[r] = line.toCharArray();
        }
        return true;
    }

    // tembok di pinggir, lantai di dalam
    private void fillEmpty() {
        for (int r = 0; r < GameMap.ROWS; r++) {
            for (int c = 0; c < GameMap.COLS; c++) {
                boolean edge = r == 0 || c == 0 || r == GameMap.ROWS - 1 || c == GameMap.COLS - 1;
                cells[r][c] = edge ? '#' : '.';
            }
        }
    }

    private List<String> toLines() {
        List<String> lines = new ArrayList<>();
        for (char[] row : cells) {
            lines.add(new String(row));
        }
        return lines;
    }
}