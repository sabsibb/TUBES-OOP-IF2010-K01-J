package nangorblast.world;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Set;

import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.enemy.LaserTrapTile;
import nangorblast.enemy.SwitchTile;
import nangorblast.player.NormalBomb;
import nangorblast.player.Player;

// pemeriksa peta; jalur dicari dengan Dijkstra berlapis waktu (posisi + sisa waktu Gate terbuka)
public class MapValidator {
    // kecepatan dasar pemain 4 tile/detik, jadi satu langkah 0.25 detik
    static final double SECONDS_PER_TILE = 1.0 / Player.BASE_SPEED;
    // Switch membuka Gate dan mematikan Laser selama 6 detik (F07.3.5)
    static final double GATE_SECONDS = 6.0;
    // Destructible Block harus dibom dulu: tunggu sumbu Normal Bomb 3 detik
    static final double BOMB_SECONDS = NormalBomb.FUSE;
    static final int START_LIVES = Player.START_LIVES;

    private static final int GATE_STEPS = (int) Math.round(GATE_SECONDS / SECONDS_PER_TILE);
    private static final int BOMB_STEPS = (int) Math.round(BOMB_SECONDS / SECONDS_PER_TILE);

    // hasil rute terbaik: nyawa hilang (diutamakan), waktu tempuh, bom untuk membuka block,
    // berapa kali Switch diinjak, dan urutan tile yang dilewati
    public record Route(int livesLost, double seconds, int bombsUsed, int switchPresses, List<Position> path) {
        public Route {
            path = List.copyOf(path);
        }
    }

    // sebelum parsing: ukuran peta dan jumlah simbol
    public void validateLayout(List<String> lines) throws InvalidMapException {
        if (lines.size() != GameMap.ROWS) {
            throw new InvalidMapException("The map must have " + GameMap.ROWS + " rows, found " + lines.size() + ".");
        }
        int p = 0, e = 0, b = 0, x = 0, s = 0, g = 0;
        for (int r = 0; r < lines.size(); r++) {
            String line = lines.get(r);
            if (line.length() != GameMap.COLS) {
                throw new InvalidMapException("Row " + (r + 1) + " must have " + GameMap.COLS
                        + " columns, found " + line.length() + ".");
            }
            for (char c : line.toCharArray()) {
                switch (c) {
                    case 'P' -> p++;
                    case 'E' -> e++;
                    case 'B' -> b++;
                    case 'X' -> x++;
                    case 'S' -> s++;
                    case 'G' -> g++;
                    default -> { }
                }
            }
        }
        expect(p, 1, "Player spawn point (P)");
        expect(e, 5, "Normal Enemy spawn points (E)");
        expect(b, 1, "Boss spawn point (B)");
        expect(x, 1, "exit (X)");
        if (g > 0 && s == 0) {
            throw new InvalidMapException("The map has a Gate (G) but no Switch (S) to open it.");
        }
    }

    // setelah parsing: spawn, jangkauan musuh, lalu rute ke boss dan pintu keluar
    public void validate(GameMap map) throws InvalidMapException {
        checkSpawns(map);
        Set<Position> closed = reachable(map, false);
        Set<Position> open = reachable(map, true);
        for (Position p : map.getEnemySpawns()) {
            if (!open.contains(p)) {
                throw new InvalidMapException("The Normal Enemy at " + label(p) + " can never be reached.");
            }
        }
        checkTarget(map, closed, open, map.getBossSpawn(), "the boss area");
        checkTarget(map, closed, open, map.getExit(), "the exit");
    }

    // BFS tanpa waktu dipakai dulu supaya pesan error-nya jelas, baru Dijkstra memeriksa waktunya
    private void checkTarget(GameMap map, Set<Position> closed, Set<Position> open, Position target, String name)
            throws InvalidMapException {
        if (!open.contains(target)) {
            throw new InvalidMapException("The player has no path to " + name + ".");
        }
        boolean switchReachable = closed.stream().anyMatch(q -> map.getTile(q) instanceof SwitchTile);
        if (!closed.contains(target) && !switchReachable) {
            throw new InvalidMapException(name.substring(0, 1).toUpperCase() + name.substring(1)
                    + " is behind a Gate, but no Switch can be reached.");
        }
        Optional<Route> route = bestRoute(map, target);
        if (route.isEmpty()) {
            throw new InvalidMapException("The gate closes before the player can reach " + name
                    + ". A switch must be within " + (int) GATE_SECONDS + " seconds of the gate.");
        }
        if (route.get().livesLost() >= START_LIVES) {
            throw new InvalidMapException("Every path to " + name + " costs " + route.get().livesLost()
                    + " lives in laser traps.");
        }
    }

    // Dijkstra di atas state (baris, kolom, sisa langkah Gate terbuka)
    // biaya dibandingkan berurutan: nyawa hilang dulu, baru jumlah langkah
    public Optional<Route> bestRoute(GameMap map, Position target) {
        int planes = GATE_STEPS + 1;
        int states = (GameMap.ROWS + 1) * (GameMap.COLS + 1) * planes;
        int[] lives = new int[states];
        int[] steps = new int[states];
        int[] parent = new int[states];
        Arrays.fill(lives, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);

        PriorityQueue<int[]> queue = new PriorityQueue<>((a, b) -> a[0] != b[0] ? a[0] - b[0] : a[1] - b[1]);
        Position start = map.getPlayerSpawn();
        int startId = id(start.row(), start.col(), 0);
        lives[startId] = 0;
        queue.add(new int[] {0, 0, start.row(), start.col(), 0});
        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            int l = cur[0], st = cur[1], r = cur[2], c = cur[3], open = cur[4];
            int curId = id(r, c, open);
            if (l != lives[curId] || st != steps[curId]) {
                continue;
            }
            if (r == target.row() && c == target.col()) {
                return Optional.of(buildRoute(map, parent, curId, l, st));
            }
            for (Direction d : Direction.values()) {
                Position next = new Position(r, c).step(d);
                if (!map.inBounds(next)) {
                    continue;
                }
                Block b = map.getBlock(next);
                if (b instanceof IndestructibleBlock) {
                    continue;
                }
                int cost = 1 + ((b != null && b.isActive()) ? BOMB_STEPS : 0);
                Tile tile = map.getTile(next);
                // Gate hanya bisa dimasuki kalau masih terbuka saat pemain tiba
                if (!tile.passableForValidation(open >= cost)) {
                    continue;
                }
                int nextOpen = (tile instanceof SwitchTile) ? GATE_STEPS : Math.max(0, open - cost);
                // Laser yang menyala (Switch tidak aktif) memakan satu nyawa
                int nextLives = l + ((tile instanceof LaserTrapTile && nextOpen == 0) ? 1 : 0);
                int nextSteps = st + cost;
                int nextId = id(next.row(), next.col(), nextOpen);
                if (nextLives < lives[nextId] || (nextLives == lives[nextId] && nextSteps < steps[nextId])) {
                    lives[nextId] = nextLives;
                    steps[nextId] = nextSteps;
                    parent[nextId] = curId;
                    queue.add(new int[] {nextLives, nextSteps, next.row(), next.col(), nextOpen});
                }
            }
        }
        return Optional.empty();
    }

    // susun ulang jalur dari parent, sekalian hitung bom dan injakan Switch
    private Route buildRoute(GameMap map, int[] parent, int endId, int livesLost, int totalSteps) {
        List<Position> path = new ArrayList<>();
        for (int s = endId; s != -1; s = parent[s]) {
            path.add(position(s));
        }
        Collections.reverse(path);
        int bombs = 0, presses = 0;
        for (int i = 1; i < path.size(); i++) {
            Position p = path.get(i);
            Block b = map.getBlock(p);
            if (b != null && b.isActive() && !(b instanceof IndestructibleBlock)) {
                bombs++;
            }
            if (map.getTile(p) instanceof SwitchTile) {
                presses++;
            }
        }
        return new Route(livesLost, totalSteps * SECONDS_PER_TILE, bombs, presses, path);
    }

    private static int id(int r, int c, int open) {
        return (r * (GameMap.COLS + 1) + c) * (GATE_STEPS + 1) + open;
    }

    private static Position position(int id) {
        int cell = id / (GATE_STEPS + 1);
        return new Position(cell / (GameMap.COLS + 1), cell % (GameMap.COLS + 1));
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
            throw new InvalidMapException("The " + name + " spawn point is missing.");
        }
        if (!map.isWalkable(p)) {
            throw new InvalidMapException("The " + name + " spawn point at " + label(p) + " is not walkable.");
        }
        if (map.getTile(p) instanceof LaserTrapTile) {
            throw new InvalidMapException("The " + name + " spawn point at " + label(p) + " is on a Laser Trap.");
        }
        if (!used.add(p)) {
            throw new InvalidMapException("The " + name + " spawn point at " + label(p) + " overlaps another spawn point.");
        }
    }

    // BFS biasa tanpa waktu; Destructible Block dianggap bisa dilewati karena bisa dibom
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
                boolean blockOk = !(map.getBlock(next) instanceof IndestructibleBlock);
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
            throw new InvalidMapException("The map must have exactly " + wanted + " " + what
                    + ", found " + actual + ".");
        }
    }

    private String label(Position p) {
        return "row " + p.row() + " column " + p.col();
    }
}