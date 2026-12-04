package nangorblast.enemy;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.function.Function;
import nangorblast.core.Position;
import nangorblast.core.Updatable;
import nangorblast.engine.Game;
import nangorblast.world.GameMap;

public class BossSequence implements Updatable {

    private final Game game;
    private final Position spawn;
    private final Queue<Function<Position, Boss>> pending;   
    private Boss current;
    private boolean currentCounted = false;                  
    private int defeatedCount = 0;

    public BossSequence(Game game, Position spawn, List<Function<Position, Boss>> order) {
        this.game = game;
        this.spawn = spawn;
        this.pending = new ArrayDeque<>(order);
        spawnNext(spawn);
    }

    @Override
    public void update(double dt) {
        if (current == null) {
            return;
        }
        if (current.isActive()) {
            current.update(dt);
        }
        if (!current.isActive() && !currentCounted) {
            currentCounted = true;
            defeatedCount++;
            if (!pending.isEmpty()) {
                spawnNext(findFreeSpawn());
            }
        }
    }

    public Boss getCurrentBoss() {
        return (current != null && current.isActive()) ? current : null;
    }

    public int getDefeatedCount() {
        return defeatedCount;
    }

    public boolean allDefeated() {
        return current == null || (!current.isActive() && pending.isEmpty());
    }

    private void spawnNext(Position at) {
        Function<Position, Boss> maker = pending.poll();
        current = (maker == null) ? null : maker.apply(at);
        currentCounted = false;
    }

    private Position findFreeSpawn() {
        if (!game.isOccupied(spawn)) {
            return spawn;
        }
        Set<Position> occupied = new HashSet<>();
        for (int r = 1; r <= GameMap.ROWS; r++) {
            for (int c = 1; c <= GameMap.COLS; c++) {
                Position p = new Position(r, c);
                if (game.isOccupied(p)) {
                    occupied.add(p);
                }
            }
        }
        return game.getCurrentMap().findNearestWalkable(spawn, occupied);
    }
}
