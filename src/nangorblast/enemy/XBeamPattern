package nangorblast.enemy;

import java.util.ArrayList;
import java.util.List;
import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.world.GameMap;

public class XBeamPattern extends BeamPattern {

    private static final double ACTIVE_DURATION = 1.5;

    public XBeamPattern() {
        super("X-Beam", ACTIVE_DURATION);
    }

    @Override
    public void lockTarget(GameMap map, Position origin, Position target, int phase) {
        List<Position> tiles = new ArrayList<>();
        tiles.add(target);
        for (Direction d : Direction.values()) {
            addRay(map, target, d, tiles);
        }
        targetTiles = List.copyOf(tiles);
    }
}
