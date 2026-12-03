package nangorblast.world;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import nangorblast.core.Position;
import nangorblast.enemy.GateTile;
import nangorblast.enemy.LaserTrapTile;
import nangorblast.enemy.SwitchTile;


// membaca file peta menjadi GameMap
public class MapLoader {
    private static final Logger log = LoggerFactory.getLogger(MapLoader.class);

    private final TileFactory tileFactory;
    private final MapValidator validator;

    public MapLoader(TileFactory f, MapValidator v) {
        this.tileFactory = f;
        this.validator = v;
    }

    public static GameMap load(String path) throws InvalidMapException {
        return createDefault().read(path);
    }

    // loader dengan semua tile yang dipakai peta E, juga dipakai MapMaker untuk validasi
    public static MapLoader createDefault() {
        TileFactory f = new TileFactory();
        // tile khusus
        f.register('S', SwitchTile::new);
        f.register('G', GateTile::new);
        f.register('L', LaserTrapTile::new);
        return new MapLoader(f, new MapValidator());
    }

    public GameMap read(String path) throws InvalidMapException {
        List<String> lines;
        try {
            lines = Files.readAllLines(Path.of(path), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new InvalidMapException("File peta tidak bisa dibaca: " + path, e);
        }
        GameMap map = parse(lines);
        log.info("peta {} berhasil dimuat", path);
        return map;
    }


    public GameMap parse(List<String> lines) throws InvalidMapException {
        List<String> rows = clean(lines);
        validator.validateLayout(rows);

        GameMap map = new GameMap();
        for (int r = 0; r < GameMap.ROWS; r++) {
            String line = rows.get(r);
            for (int c = 0; c < GameMap.COLS; c++) {
                char s = line.charAt(c);
                Position p = new Position(r + 1, c + 1);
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