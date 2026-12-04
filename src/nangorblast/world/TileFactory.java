package nangorblast.world;

import java.util.HashMap;
import java.util.Map;

import nangorblast.core.Position;

public class TileFactory {
    // membuat tile dari simbol peta, tile baru cukup diregister, kelas ini tidak dapat diubah 
    private final Map<Character, TileCreator> creators = new HashMap<>();

    public TileFactory() {
        // simbol yang lantainya tile biasa, lalu block dan spawn akan dipasang MapLoader di atasnya
        for (char s : new char[] {'.', '#', 'D', 'P', 'E', 'B'}) {
            creators.put(s, FloorTile::new);
        }
        creators.put('X', ExitTile::new);
    }

    public void register(char symbol, TileCreator c) {
        creators.put(symbol, c);
    }

    public boolean isTileSymbol(char symbol) {
        return creators.containsKey(symbol);
    }

    public Tile createTile(char symbol, Position p) {
        TileCreator c = creators.get(symbol);
        if (c == null) {
            throw new IllegalArgumentException("Simbol tile tidak dikenal: '" + symbol + "'");
        }
        return c.create(p);
    }
}