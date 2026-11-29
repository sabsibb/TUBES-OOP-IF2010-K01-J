package nangorblast.ui;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.engine.KeyMap;
import nangorblast.world.GameMap;
import nangorblast.world.InvalidMapException;
import nangorblast.world.MapLoader;

// editor peta (bonus B03), peta disimpan hanya kalau lolos MapValidator
public class MapMaker {
    private static final Logger log = LoggerFactory.getLogger(MapMaker.class);
    private static final String TEMPLATE_PATH = "config/maps/black_fortress.txt";
    private static final char[] BRUSHES = {'.', '#', 'D', 'P', 'E', 'B', 'X', 'S', 'G', 'L'};

    private final char[][] cells = new char[GameMap.ROWS][GameMap.COLS];
    private final MapLoader loader;
    private Position cursor = new Position(1, 1);
    private int brushIndex = 1;
    private String path;
    private String message;

    public MapMaker(MapLoader loader) {
        this.loader = loader;
    }

    // buka peta buatan sebelumnya. kalau belum ada, mulai dari peta Black Fortress
    public void open(String path) {
        this.path = path;
        cursor = new Position(1, 1);
        if (readInto(path)) {
            message = "Membuka " + path;
        } else if (readInto(TEMPLATE_PATH)) {
            message = "Peta baru, dimulai dari Black Fortress";
        } else {
            fillEmpty();
            message = "Peta baru, dimulai dari peta kosong";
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
        } else if (key == 'p') {
            if (save(path)) {
                return MenuAction.PLAY_CUSTOM_MAP;
            }
        } else if (key == KeyMap.ESC) {
            return MenuAction.CLOSE_MAP_MAKER;
        } else {
            message = "Tombol tidak dipakai di Map Maker.";
        }
        return MenuAction.NONE;
    }

    // salinan isi peta, supaya renderer tidak mengubah data editor
    public char[][] getCells() {
        char[][] copy = new char[GameMap.ROWS][];
        for (int r = 0; r < GameMap.ROWS; r++) {
            copy[r] = cells[r].clone();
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

    // P, B, dan X cuma boleh satu, jadi yang lama dihapus terlebih dahulu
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
        message = null;
    }

    private boolean save(String target) {
        List<String> lines = toLines();
        try {
            loader.parse(lines);
        } catch (InvalidMapException e) {
            message = "Belum bisa disimpan: " + e.getMessage();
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
            message = "Gagal menyimpan file: " + e.getMessage();
            return false;
        }
        log.info("peta buatan disimpan ke {}", target);
        message = "Peta tersimpan ke " + target;
        return true;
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