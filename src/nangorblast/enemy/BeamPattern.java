package nangorblast.enemy;

import java.util.List;
import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.world.Block;
import nangorblast.world.GameMap;

public abstract class BeamPattern implements AttackPattern {

    private final String name;
    private final double activeDuration;
    protected List<Position> targetTiles = List.of();

    protected BeamPattern(String name, double activeDuration) {
        this.name = name;
        this.activeDuration = activeDuration;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public List<Position> getTargetTiles() {
        return targetTiles;
    }

    @Override
    public double getActiveDuration() {
        return activeDuration;
    }

    @Override
    public boolean triggersVulnerability() {
        return true;
    }

    protected static void addRay(GameMap map, Position start, Direction d, List<Position> out) {
        Position p = start.step(d);
        while (!isBlocked(map, p)) {
            out.add(p);
            p = p.step(d);
        }
    }

    private static boolean isBlocked(GameMap map, Position p) {
        if (!map.inBounds(p)) {
            return true;
        }
        Block b = map.getBlock(p);
        return b != null && b.isActive();
    }
}
