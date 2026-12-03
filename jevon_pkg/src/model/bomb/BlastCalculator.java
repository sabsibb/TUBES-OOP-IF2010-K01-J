package model.bomb;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import model.Position;
import model.enums.BombType;
import model.enums.Direction;
import model.map.Block;
import model.map.GameMap;

// Menghitung jangkauan ledakan bom ke empat arah hingga mencapai batas atau block penghalang.
public final class BlastCalculator {
    public BlastArea compute(Position origin, int range, BombType t, GameMap map) {
        Set<Position> tiles = new LinkedHashSet<>();
        Set<Position> destroyed = new LinkedHashSet<>();
        tiles.add(origin);
        for (Direction d : Direction.values()) {
            Position p = origin;
            for (int i = 0; i < range; i++) {
                p = p.step(d);
                if (!map.isInside(p)) break;
                Optional<Block> block = map.getBlock(p);
                if (block.isPresent() && block.get().stopsExplosion()) {
                    if (block.get().isDestroyedBy(t)) destroyed.add(p); // Menyimpan posisi block yang hancur, bukan tile yang terkena ledakan.
                    break;
                }
                tiles.add(p);
            }
        }
        return new BlastArea(tiles, destroyed);
    }
}