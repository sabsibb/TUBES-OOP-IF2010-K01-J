package nangorblast.enemy;

import java.util.List;
import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.world.GameMap;

public class PatrolRoute {

    private static final int MAX_LENGTH = 4;   

    private final List<Position> waypoints;
    private int index = 0;

    public PatrolRoute(List<Position> waypoints) {
        if (waypoints.isEmpty()) {
            throw new IllegalArgumentException("jalur patrol tidak boleh kosong");
        }
        this.waypoints = List.copyOf(waypoints);
    }

    public Position currentTarget(Position current) {
        if (current.equals(waypoints.get(index))) {
            index = (index + 1) % waypoints.size();
        }
        return waypoints.get(index);
    }

    public List<Position> getWaypoints() {
        return waypoints;
    }

    public static PatrolRoute forSpawn(GameMap map, Position spawn) {
        Direction[] order = {Direction.LEFT, Direction.RIGHT, Direction.UP, Direction.DOWN};
        Position bestEnd = spawn;
        int bestLength = 0;
        for (Direction d : order) {
            int length = 0;
            Position end = spawn;
            Position next = spawn.step(d);
            while (length < MAX_LENGTH && map.isWalkable(next)) {
                end = next;
                length++;
                next = next.step(d);
            }
            if (length > bestLength) {
                bestLength = length;
                bestEnd = end;
            }
        }
        return new PatrolRoute(bestLength == 0 ? List.of(spawn) : List.of(spawn, bestEnd));
    }
}
