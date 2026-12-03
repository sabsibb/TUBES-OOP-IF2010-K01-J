package nangorblast.player;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.world.Block;
import nangorblast.world.DestructibleBlock;
import nangorblast.world.GameMap;

// D hancur -> 30% muncul power-up acak. satu D dipilih dari awal buat remote detonator (wajib ada 1)
public final class PowerUpSpawner {

    public static final double DROP_CHANCE = 0.30;

    private static final Logger log = LoggerFactory.getLogger(PowerUpSpawner.class);

    private final Random random;
    private final List<PowerUp> powerUps = new ArrayList<>();
    private GameMap preparedMap;
    private Position guaranteedRemote;

    public PowerUpSpawner(Random random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    // dipanggil tiap map baru dimuat
    public void prepare(GameMap map) {
        Objects.requireNonNull(map, "map");
        preparedMap = map;
        powerUps.clear();
        map.setBlockDestroyedListener(this::onBlockDestroyed);

        List<Position> candidates = reachableDestructibles(map);
        if (!candidates.isEmpty()) {
            guaranteedRemote = candidates.get(random.nextInt(candidates.size()));
            log.debug("Remote Detonator dijamin ada di block {}", guaranteedRemote);
            return;
        }
        // kalau ga ada D yang kejangkau, taruh langsung di lantai
        guaranteedRemote = null;
        List<Position> floor = reachableFloor(map);
        floor.remove(map.getPlayerSpawn());
        if (!floor.isEmpty()) {
            place(floor.get(random.nextInt(floor.size())), PowerUpType.REMOTE_DETONATOR);
        } else {
            log.warn("tidak ada tempat untuk Remote Detonator di peta ini");
        }
    }

    public void onBlockDestroyed(Position p) {
        Objects.requireNonNull(p, "position");
        if (p.equals(guaranteedRemote)) {
            guaranteedRemote = null;
            place(p, PowerUpType.REMOTE_DETONATOR);
            return;
        }
        if (random.nextDouble() < DROP_CHANCE) {
            PowerUpType[] all = PowerUpType.values();
            place(p, all[random.nextInt(all.length)]);
        }
    }

    public void place(Position p, PowerUpType type) {
        powerUps.add(new PowerUp(p, type));
    }

    // power-up cuma bisa diambil pemain
    public void update(double dt, Game game) {
        Objects.requireNonNull(game, "game");
        if (preparedMap != game.getCurrentMap()) {
            prepare(game.getCurrentMap());
        }
        for (Player p : game.getPlayers()) {
            if (!p.isAlive() || p.isWaitingRespawn()) {
                continue;
            }
            for (PowerUp u : powerUps) {
                if (u.isActive() && u.getPosition().equals(p.getPosition())) {
                    u.collect(p);
                    log.debug("P{} mengambil {}", p.getIndex() + 1, u.getType());
                }
            }
        }
        powerUps.removeIf(u -> !u.isActive());
    }

    // BFS dari spawn, gate dianggap bisa dibuka & D bisa dibom
    private List<Position> reachableDestructibles(GameMap map) {
        List<Position> found = new ArrayList<>();
        for (Position q : explore(map)) {
            if (map.getBlock(q) instanceof DestructibleBlock) {
                found.add(q);
            }
        }
        return found;
    }

    private List<Position> reachableFloor(GameMap map) {
        List<Position> found = new ArrayList<>();
        for (Position q : explore(map)) {
            if (map.isWalkable(q)) {
                found.add(q);
            }
        }
        return found;
    }

    private List<Position> explore(GameMap map) {
        Position start = map.getPlayerSpawn();
        Set<Position> seen = new HashSet<>();
        List<Position> order = new ArrayList<>();
        Deque<Position> queue = new ArrayDeque<>();
        seen.add(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            Position cur = queue.poll();
            order.add(cur);
            for (Direction d : Direction.values()) {
                Position next = cur.step(d);
                if (map.inBounds(next) && !seen.contains(next) && canPass(map, next)) {
                    seen.add(next);
                    queue.add(next);
                }
            }
        }
        return order;
    }

    private static boolean canPass(GameMap map, Position p) {
        Block b = map.getBlock(p);
        if (b != null && b.isActive()) {
            return b instanceof DestructibleBlock;
        }
        return map.getTile(p) != null && map.getTile(p).passableForValidation(true);
    }

    public List<PowerUp> getPowerUps() {
        return Collections.unmodifiableList(new ArrayList<>(powerUps));
    }

    public Position getGuaranteedRemoteBlock() {
        return guaranteedRemote;
    }
}
