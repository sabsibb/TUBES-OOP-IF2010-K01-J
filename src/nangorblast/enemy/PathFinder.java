package nangorblast.enemy;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import nangorblast.core.Direction;
import nangorblast.core.Position;

public final class PathFinder {

    private PathFinder() {
    }

    /**
     * @param from     posisi sekarang
     * @param to       tujuan
     * @param passable true kalau sebuah tile boleh dilewati (tujuan sendiri tidak diperiksa)
     * @return tile di sebelah `from` yang harus dilangkahi, atau kosong kalau sudah sampai atau tidak ada jalan
     */
    public static Optional<Position> nextStep(Position from, Position to, Predicate<Position> passable) {
        if (from.equals(to)) {
            return Optional.empty();
        }
        Map<Position, Position> cameFrom = new HashMap<>();   
        Deque<Position> queue = new ArrayDeque<>();
        cameFrom.put(from, from);
        queue.add(from);

        while (!queue.isEmpty()) {
            Position current = queue.poll();
            for (Direction d : Direction.values()) {
                Position next = current.step(d);
                if (cameFrom.containsKey(next)) {
                    continue;
                }
                if (!next.equals(to) && !passable.test(next)) {
                    continue;
                }
                cameFrom.put(next, current);
                if (next.equals(to)) {
                    return Optional.of(firstStep(cameFrom, from, to));
                }
                queue.add(next);
            }
        }
        return Optional.empty();
    }

    private static Position firstStep(Map<Position, Position> cameFrom, Position from, Position to) {
        Position step = to;
        while (!cameFrom.get(step).equals(from)) {
            step = cameFrom.get(step);
        }
        return step;
    }
}
