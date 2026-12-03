package nangorblast.world;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import nangorblast.core.Direction;
import nangorblast.core.Position;

public class MapValidator {
    // sebelum parsing: pengaturan ukuran dan jumlah simbol
    public void validateLayout(List<String> lines) throws InvalidMapException {
        if (lines.size() != GameMap.ROWS) {
            throw new InvalidMapException("Peta harus " + GameMap.ROWS + " baris, ditemukan " + lines.size() + ".");
        }
        int p = 0, e = 0, b = 0, x = 0;
        for (int r = 0; r < lines.size(); r++) {
            String line = lines.get(r);
            if (line.length() != GameMap.COLS) {
                throw new InvalidMapException("Baris " + (r + 1) + " harus " + GameMap.COLS
                        + " kolom, ditemukan " + line.length() + ".");
            }
            for (char c : line.toCharArray()) {
                switch (c) {
                    case 'P': p++; break;
                    case 'E': e++; break;
                    case 'B': b++; break;
                    case 'X': x++; break;
                    default: break;
                }
            }
        }
        expect(p, 1, "titik spawn Player (P)");
        expect(e, 5, "titik spawn Normal Enemy (E)");
        expect(b, 1, "titik spawn Boss (B)");
        expect(x, 1, "pintu keluar (X)");
    }

    // setelah parsing: pengaturan spawn dan jalur
    public void validate(GameMap map) throws InvalidMapException {
        checkSpawns(map);

        Set<Position> reach = reachable(map, false);
        // kalau ada Switch yang terjangkau oleh pemain, Gate bisa dibuka
        boolean switchReachable = reach.stream()
                .anyMatch(q -> map.getTile(q).symbol() == 'S');
        if (switchReachable) {
            reach = reachable(map, true);
        }
        if (!reach.contains(map.getBossSpawn())) {
            throw new InvalidMapException("Player tidak punya jalur ke area boss.");
        }
        if (!reach.contains(map.getExit())) {
            throw new InvalidMapException("Player tidak punya jalur ke pintu keluar.");
        }
    }

    private void checkSpawns(GameMap map) throws InvalidMapException {
        Set<Position> used = new HashSet<>();
        checkSpawn(map, map.getPlayerSpawn(), "Player", used);
        for (Position p : map.getEnemySpawns()) {
            checkSpawn(map, p, "Normal Enemy", used);
        }
        checkSpawn(map, map.getBossSpawn(), "Boss", used);
    }

    private void checkSpawn(GameMap map, Position p, String name, Set<Position> used)
            throws InvalidMapException {
        if (p == null) {
            throw new InvalidMapException("Titik spawn " + name + " tidak ada.");
        }
        if (!map.isWalkable(p)) {
            throw new InvalidMapException("Titik spawn " + name + " di " + label(p) + " tidak bisa dilalui.");
        }
        if (!used.add(p)) {
            throw new InvalidMapException("Titik spawn " + name + " di " + label(p) + " bertumpuk dengan spawn lain.");
        }
    }

    // Destructible Block dianggap bisa dilewati karena bisa dibom
    private Set<Position> reachable(GameMap map, boolean switchActive) {
        Set<Position> visited = new HashSet<>();
        Deque<Position> queue = new ArrayDeque<>();
        Position start = map.getPlayerSpawn();
        visited.add(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            Position cur = queue.poll();
            for (Direction d : Direction.values()) {
                Position next = cur.step(d);
                if (!map.inBounds(next) || visited.contains(next)) {
                    continue;
                }
                Block b = map.getBlock(next);
                boolean blockOk = b == null || !(b instanceof IndestructibleBlock);
                if (blockOk && map.getTile(next).passableForValidation(switchActive)) {
                    visited.add(next);
                    queue.add(next);
                }
            }
        }
        return visited;
    }

    private void expect(int actual, int wanted, String what) throws InvalidMapException {
        if (actual != wanted) {
            throw new InvalidMapException("Peta harus punya tepat " + wanted + " " + what
                    + ", ditemukan " + actual + ".");
        }
    }

    private String label(Position p) {
        return "baris " + p.row() + " kolom " + p.col();
    }
}