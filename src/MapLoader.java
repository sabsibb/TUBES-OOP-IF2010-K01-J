import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// membaca file peta menjadi GameMap
public class MapLoader {
    private final TileFactory tileFactory;
    private final MapValidator validator;

    public MapLoader(TileFactory f, MapValidator v) {
        this.tileFactory = f;
        this.validator = v;
    }

    public GameMap load(String path) throws InvalidMapException {
        List<String> lines;
        try {
            lines = Files.readAllLines(Path.of(path), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new InvalidMapException("File peta tidak bisa dibaca: " + path, e);
        }
        return parse(lines);
    }

    public GameMap parse(List<String> lines) throws InvalidMapException {
        List<String> rows = clean(lines);
        validator.validateLayout(rows);

        GameMap map = new GameMap();
        for (int r = 0; r < GameMap.ROWS; r++) {
            String line = rows.get(r);
            for (int c = 0; c < GameMap.COLS; c++) {
                char s = line.charAt(c);
                Position p = new Position(r, c);
                if (!tileFactory.isTileSymbol(s)) {
                    throw new InvalidMapException("Simbol '" + s + "' tidak dikenal di baris "
                            + (r + 1) + " kolom " + (c + 1) + ".");
                }
                map.setTile(p, tileFactory.createTile(s, p));
                switch (s) {
                    case '#': map.setBlock(p, new IndestructibleBlock(p)); break;
                    case 'D': map.setBlock(p, new DestructibleBlock(p)); break;
                    case 'P': map.setPlayerSpawn(p); break;
                    case 'E': map.addEnemySpawn(p); break;
                    case 'B': map.setBossSpawn(p); break;
                    case 'X': map.setExit(p); break;
                    default: break;
                }
            }
        }
        validator.validate(map);
        return map;
    }

    // buang spasi dan whitespace di ujung baris dan baris kosong di akhir file
    private List<String> clean(List<String> lines) {
        List<String> out = new ArrayList<>();
        for (String l : lines) {
            out.add(l.stripTrailing());
        }
        while (!out.isEmpty() && out.get(out.size() - 1).isEmpty()) {
            out.remove(out.size() - 1);
        }
        return out;
    }
}