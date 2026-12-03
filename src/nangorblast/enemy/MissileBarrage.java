package nangorblast.enemy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

import nangorblast.core.Position;
import nangorblast.world.GameMap;

// 3 target (fase 2: 5), 1 di posisi pemain sisanya acak
public final class MissileBarrage implements AttackPattern {

    private final Random random;
    private List<Position> targets = List.of();

    public MissileBarrage(Random random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    public String getName() {
        return "Missile Barrage";
    }

    @Override
    public void lockTarget(GameMap map, Position origin, Position target, int phase) {
        int count = phase >= 2 ? 5 : 3;
        List<Position> empty = new ArrayList<>();
        for (int r = 1; r <= GameMap.ROWS; r++) {
            for (int c = 1; c <= GameMap.COLS; c++) {
                Position p = new Position(r, c);
                if (!p.equals(target) && map.isWalkable(p)) {
                    empty.add(p);
                }
            }
        }
        Collections.shuffle(empty, random);
        List<Position> chosen = new ArrayList<>();
        chosen.add(target);
        for (int i = 0; i < empty.size() && chosen.size() < count; i++) {
            chosen.add(empty.get(i));
        }
        targets = List.copyOf(chosen);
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
