package nangorblast.enemy;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.world.GameMap;

public class VegaBeamPattern extends BeamPattern {

    private static final double ACTIVE_DURATION = 1.0;

    private final Random random;

    public VegaBeamPattern(Random random) {
        super("Vega Beam", ACTIVE_DURATION);
        this.random = random;
    }

    @Override
    public void lockTarget(GameMap map, Position origin, Position target, int phase) {
        List<Position> tiles = new ArrayList<>();
        tiles.add(target);
        if (random.nextBoolean()) {
            addRay(map, target, Direction.LEFT, tiles);
            addRay(map, target, Direction.RIGHT, tiles);
        } else {
            addRay(map, target, Direction.UP, tiles);
            addRay(map, target, Direction.DOWN, tiles);
        }
        targetTiles = List.copyOf(tiles);
    }
}
