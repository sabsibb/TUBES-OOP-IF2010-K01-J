package nangorblast.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

import nangorblast.core.Direction;
import nangorblast.core.Position;

/**
 * Menghitung rute tercepat dan paling aman dari spawn ke boss lalu ke pintu keluar.
 * Pakai Dijkstra di atas state (posisi, sisa jendela Switch, Laser yang sudah kena).
 * Biaya dibandingkan urut: nyawa yang hilang dulu, baru jumlah langkah.
 *
 * Yang dihitung hanya waktu jalan dan menunggu bom, waktu melawan boss tidak masuk.
 * Jadi hasilnya batas bawah. Destructible Block yang sudah dihancurkan di jalur yang sama
 * tidak dihitung lagi, termasuk di perjalanan dari boss ke pintu keluar. Daftar block yang
 * sudah hancur tidak ikut menjadi bagian state, jadi hasilnya kadang sedikit lebih pesimis,
 * tapi tidak pernah lebih optimis dari kenyataan.
 */
public class TimedRoutePlanner {
    private static final int MAX_LIVES = 3;
    private static final double WINDOW_SECONDS = 6.0;
    private static final double BOMB_SECONDS = 3.5; // sumbu 3 detik + ledakan 0,5 detik
    private static final double TIME_LIMIT_SECONDS = 300.0;
    private static final int MAX_LASER_BITS = 62;
    private static final long LIVES_WEIGHT = 1_000_000L;
    // batas jumlah state supaya peta dengan puluhan Laser tidak menghabiskan memori
    private static final int MAX_STATES = 1_000_000;

    private final GameMap map;
    private final Map<Position, Integer> laserId = new HashMap<>();

    public TimedRoutePlanner(GameMap map) {
        this.map = map;
        for (int r = 1; r <= GameMap.ROWS; r++) {
            for (int c = 1; c <= GameMap.COLS; c++) {
                Position p = new Position(r, c);
                if (symbolAt(p) == 'L') {
                    laserId.put(p, Math.min(laserId.size(), MAX_LASER_BITS));
                }
            }
        }
    }

    public RoutePlan plan(double speed) {
        int window = (int) Math.floor(WINDOW_SECONDS * speed);
        int bombWait = (int) Math.ceil(BOMB_SECONDS * speed);
        int stepLimit = (int) Math.floor(TIME_LIMIT_SECONDS * speed);

        try {
            return planWith(speed, window, bombWait, stepLimit);
        } catch (TooComplexException e) {
            return RoutePlan.failed(speed, FailReason.TOO_COMPLEX);
        }
    }

    public List<RoutePlan> plan(double... speeds) {
        List<RoutePlan> out = new ArrayList<>();
        for (double s : speeds) {
            out.add(plan(s));
        }
        return out;
    }

    private RoutePlan planWith(double speed, int window, int bombWait, int stepLimit) {
        Leg first = run(map.getPlayerSpawn(), map.getBossSpawn(), 0, Set.of(), window, bombWait, MAX_LIVES, false);
        Leg second = (first == null) ? null
                : run(map.getBossSpawn(), map.getExit(), first.livesLost, first.destroyed,
                        window, bombWait, MAX_LIVES, false);

        if (first == null || second == null) {
            // coba lagi tanpa Laser, untuk tahu penyebabnya. Laser tidak menghalangi jalan,
            // jadi kalau tanpa Laser bisa, berarti yang bermasalah adalah nyawa
            Leg a = run(map.getPlayerSpawn(), map.getBossSpawn(), 0, Set.of(), window, bombWait, Integer.MAX_VALUE, true);
            Leg b = (a == null) ? null
                    : run(map.getBossSpawn(), map.getExit(), 0, a.destroyed, window, bombWait, Integer.MAX_VALUE, true);
            FailReason why = (a != null && b != null) ? FailReason.TOO_MANY_LIVES : FailReason.GATE_TOO_FAR;
            return RoutePlan.failed(speed, why);
        }

        int steps = first.steps + second.steps;
        Set<String> tricks = new LinkedHashSet<>(first.tricks);
        tricks.addAll(second.tricks);
        double seconds = steps / speed;

        // petak boss ada di akhir bagian pertama dan awal bagian kedua, jadi cukup ditulis sekali
        List<Position> path = new ArrayList<>(first.path);
        path.addAll(second.path.subList(1, second.path.size()));
        int switchPresses = first.switchPresses + second.switchPresses;

        if (steps > stepLimit) {
            return new RoutePlan(speed, false, FailReason.OVER_TIME, second.livesLost, seconds, tricks,
                    path, second.destroyed.size(), switchPresses);
        }
        return new RoutePlan(speed, true, FailReason.NONE, second.livesLost, seconds, tricks,
                path, second.destroyed.size(), switchPresses);
    }

    // satu bagian perjalanan: dari 'from' ke 'goal', nyawa yang sudah hilang dibawa dari bagian sebelumnya
    // ignoreLasers = true dipakai untuk mencari penyebab gagal, Laser dianggap lantai biasa
    private Leg run(Position from, Position goal, int livesLostBefore, Set<Position> destroyedBefore,
                    int window, int bombWait, int maxLives, boolean ignoreLasers) {
        Position spawn = map.getPlayerSpawn();
        Map<State, Long> best = new HashMap<>();
        PriorityQueue<Node> queue = new PriorityQueue<>();

        State start = new State(from, 0, 0L);
        best.put(start, cost(livesLostBefore, 0));
        queue.add(new Node(start, from, null, livesLostBefore, 0, 0, new LinkedHashSet<>(), destroyedBefore));

        while (!queue.isEmpty()) {
            Node cur = queue.poll();
            long known = best.getOrDefault(cur.state, Long.MAX_VALUE);
            if (cost(cur.livesLost, cur.steps) > known) {
                continue;
            }
            if (cur.state.pos.equals(goal)) {
                return new Leg(cur.livesLost, cur.steps, cur.switchPresses, cur.tricks, cur.destroyed, pathTo(cur));
            }
            for (Direction d : Direction.values()) {
                Position next = cur.state.pos.step(d);
                if (!map.inBounds(next)) {
                    continue;
                }
                char sym = symbolAt(next);
                boolean destructible = map.getBlock(next) instanceof DestructibleBlock
                        && !cur.destroyed.contains(next);
                if (map.getBlock(next) instanceof IndestructibleBlock) {
                    continue;
                }
                if (sym == 'G' && cur.state.window == 0) {
                    continue; // Gate sedang tertutup
                }

                int steps = cur.steps + 1;
                int newWindow = Math.max(cur.state.window - 1, 0);
                long mask = cur.state.laserMask;
                int lives = cur.livesLost;
                int presses = cur.switchPresses;
                Position where = next;
                Set<String> tricks = cur.tricks;
                Set<Position> destroyed = cur.destroyed;

                if (destructible) {
                    steps += bombWait;
                    tricks = with(tricks, "bom");
                    destroyed = withPos(destroyed, next);
                }
                if (sym == 'S') {
                    newWindow = window;
                    mask = 0L; // periode aktif Laser baru dimulai lagi setelah Switch
                    presses++;
                    tricks = with(tricks, "Switch");
                }
                if (sym == 'L' && !ignoreLasers && newWindow == 0) {
                    long bit = 1L << laserId.get(next);
                    if ((mask & bit) == 0) {
                        lives++;
                        mask |= bit;
                        where = spawn; // kena Laser, player balik ke spawn
                        tricks = with(tricks, "kena Laser");
                    }
                }
                if (lives >= maxLives) {
                    continue;
                }

                State s = new State(where, newWindow, mask);
                long c = cost(lives, steps);
                if (c < best.getOrDefault(s, Long.MAX_VALUE)) {
                    best.put(s, c);
                    if (best.size() > MAX_STATES) {
                        throw new TooComplexException();
                    }
                    queue.add(new Node(s, next, cur, lives, steps, presses, tricks, destroyed));
                }
            }
        }
        return null;
    }

    // petak yang dilewati dari awal sampai node ini, dibaca dari belakang lewat parent
    private static List<Position> pathTo(Node last) {
        List<Position> path = new ArrayList<>();
        for (Node n = last; n != null; n = n.parent) {
            path.add(n.stepped);
        }
        Collections.reverse(path);
        return path;
    }

    private static Set<String> with(Set<String> old, String add) {
        if (old.contains(add)) {
            return old;
        }
        Set<String> n = new LinkedHashSet<>(old);
        n.add(add);
        return n;
    }

    private static Set<Position> withPos(Set<Position> old, Position add) {
        Set<Position> n = new HashSet<>(old);
        n.add(add);
        return n;
    }

    private static long cost(int livesLost, int steps) {
        return livesLost * LIVES_WEIGHT + steps;
    }

    private char symbolAt(Position p) {
        // Gate dan Laser mengganti huruf kecil/besar sesuai kondisinya, jadi disamakan dulu
        return Character.toUpperCase(map.getTile(p).symbol());
    }

    private record State(Position pos, int window, long laserMask) { }

    private record Leg(int livesLost, int steps, int switchPresses, Set<String> tricks,
                       Set<Position> destroyed, List<Position> path) { }

    // dilempar kalau state yang diperiksa melewati MAX_STATES
    private static final class TooComplexException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    private static final class Node implements Comparable<Node> {
        final State state;
        final Position stepped; // petak yang benar-benar diinjak, beda dengan state.pos kalau kena Laser
        final Node parent;
        final int livesLost;
        final int steps;
        final int switchPresses;
        final Set<String> tricks;
        final Set<Position> destroyed;

        Node(State state, Position stepped, Node parent, int livesLost, int steps, int switchPresses,
             Set<String> tricks, Set<Position> destroyed) {
            this.state = state;
            this.stepped = stepped;
            this.parent = parent;
            this.livesLost = livesLost;
            this.steps = steps;
            this.switchPresses = switchPresses;
            this.tricks = tricks;
            this.destroyed = destroyed;
        }

        @Override
        public int compareTo(Node o) {
            return Long.compare(cost(livesLost, steps), cost(o.livesLost, o.steps));
        }
    }
}
