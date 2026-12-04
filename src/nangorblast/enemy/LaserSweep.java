package nangorblast.enemy;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.world.GameMap;

// 1 baris/kolom di posisi pemain (fase 2 jadi 2 yang sebelahan), sinarnya stop di block
public final class LaserSweep implements AttackPattern {

    private final Random random;
    private List<Position> targets = List.of();

    public LaserSweep(Random random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    public String getName() {
        return "Laser Sweep";
    }

    @Override
    public void lockTarget(GameMap map, Position origin, Position target, int phase) {
        boolean horizontal = random.nextBoolean();
        Set<Position> area = new LinkedHashSet<>(line(map, target, horizontal));
        if (phase >= 2) {
            Position neighbor = pickNeighborLine(map, target, horizontal);
            if (neighbor != null) {
                area.addAll(line(map, neighbor, horizontal));
            }
        }
        targets = List.copyOf(area);
    }

    // pilih sisi acak, kalau ga bisa pindah ke sisi satunya
    private Position pickNeighborLine(GameMap map, Position target, boolean horizontal) {
        Direction first = horizontal ? (random.nextBoolean() ? Direction.UP : Direction.DOWN)
                : (random.nextBoolean() ? Direction.LEFT : Direction.RIGHT);
        for (Direction d : List.of(first, first.opposite())) {
            Position p = target.step(d);
            if (map.inBounds(p) && !hasBlock(map, p)) {
                return p;
            }
        }
        return null;
    }

    private static List<Position> line(GameMap map, Position start, boolean horizontal) {
        List<Position> out = new ArrayList<>();
        if (!map.inBounds(start) || hasBlock(map, start)) {
            return out;
        }
        out.add(start);
        Direction[] dirs = horizontal ? new Direction[] {Direction.LEFT, Direction.RIGHT}
                : new Direction[] {Direction.UP, Direction.DOWN};
        for (Direction d : dirs) {
            Position cur = start.step(d);
            while (map.inBounds(cur) && !hasBlock(map, cur)) {
                out.add(cur);
                cur = cur.step(d);
            }
        }
        return out;
    }

    private static boolean hasBlock(GameMap map, Position p) {
        return map.getBlock(p) != null && map.getBlock(p).isActive();
    }

    @Override
    public List<Position> getTargetTiles() {
        return targets;
    }

    @Override
    public double getActiveDuration() {
        return 1.0;
    }

    @Override
    public boolean triggersVulnerability() {
        return true;
    }
}
