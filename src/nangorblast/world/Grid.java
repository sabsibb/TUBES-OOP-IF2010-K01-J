package nangorblast.world;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

import nangorblast.core.Direction;
import nangorblast.core.Position;

//grid (implementasi generic) yang akan dipakai untuk GameMap
public class Grid<T>{
    private final int rows;
    private final int cols;
    private final Object[][] cells;

    public Grid(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.cells = new Object[rows][cols];
    }

    public boolean inBounds(Position p) {
        return p.row() >= 1 && p.row() <= rows && p.col() >= 1 && p.col() <= cols;
    }

    @SuppressWarnings("unchecked")
    public T get(Position p) {
        if (!inBounds(p)) {
            return null;
        }
        return (T) cells[p.row() - 1][p.col() - 1];
    }

    public void set(Position p, T value) {
        if (!inBounds(p)) {
            throw new IndexOutOfBoundsException("Posisi di luar grid: " + p);
        }
        cells[p.row() - 1][p.col() - 1] = value;
    }

    public Optional<Position> findNearest(Position start, Predicate<Position> canPass, Predicate<Position> isTarget) {
        if (!inBounds(start)) {
            return Optional.empty();
        }
        Deque<Position> queue = new ArrayDeque<>();
        Set<Position> visited = new HashSet<>();
        queue.add(start);
        visited.add(start);
        while (!queue.isEmpty()) {
            Position cur = queue.poll();
            if (isTarget.test(cur)) {
                return Optional.of(cur);
            }
            for (Direction d : Direction.values()) {
                Position next = cur.step(d);
                if (inBounds(next) && !visited.contains(next) && canPass.test(next)) {
                    visited.add(next);
                    queue.add(next);
                }
            }
        }
        return Optional.empty();
    }
}
