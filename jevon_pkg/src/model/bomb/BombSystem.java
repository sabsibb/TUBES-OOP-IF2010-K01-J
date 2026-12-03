
package model.bomb;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import model.Position;
import model.Resettable;
import model.entity.Explosion;
import model.entity.Player;
import model.enums.BombType;
import model.enums.Direction;
import model.map.GameMap;

/**
 * Mengatur bomb dan ledakan selama permainan, mulai dari memasang bomb,
 * menghitung fuse, sampai menangani ledakan berantai dan damage.
 */
public final class BombSystem implements Resettable {
    private static final double SLIDE_STEP_SECONDS = 0.1; // Waktu yang dibutuhkan bomb untuk maju satu tile.
    private final List<Bomb> bombs = new ArrayList<>();
    private final List<Explosion> explosions = new ArrayList<>();
    private List<Player> players = List.of();
    private GameMap map;
    private final BlastCalculator calculator = new BlastCalculator();
    private Consumer<Position> onBlockDestroyed = p -> { };

    public void attach(GameMap map, List<Player> players) {
        this.map = map;
        this.players = List.copyOf(players);
    }

    public void setOnBlockDestroyed(Consumer<Position> h) {
        this.onBlockDestroyed = (h == null) ? p -> { } : h;
    }

    // Memasang bomb di posisi Player jika kapasitas masih tersedia.
    public Optional<Bomb> place(Player p) {
        if (!p.canPlaceBomb() || hasBombAt(p.getPosition())) return Optional.empty();
        BombType type = p.getSelectedBombType();
        if (type == BombType.REMOTE && !p.isRemoteUnlocked()) return Optional.empty();
        Bomb bomb = BombFactory.create(type, p.getPosition(), p);
        bombs.add(bomb);
        p.onBombPlaced();
        return Optional.of(bomb);
    }

    // Meledakkan semua Remote Bomb yang dimiliki Player.
    public boolean detonate(Player p) {
        boolean any = false;
        for (Bomb b : bombs) {
            if (b.isActive() && b.getOwner() == p && b.getType() == BombType.REMOTE) {
                b.trigger();
                any = true;
            }
        }
        if (any) explodeReadyBombs();
        return any;
    }

    // Menendang bomb di depan Player ke arah yang sedang dihadapi.
    public boolean kick(Player p) {
        Direction dir = p.getDirection();
        Position front = p.getPosition().step(dir);
        for (Bomb b : bombs) {
            if (b.isActive() && b.getPosition().equals(front)) {
                if (!canSlideTo(front.step(dir))) return false;
                b.kickTo(dir);
                return true;
            }
        }
        return false;
    }

    // Mengumpulkan tile yang berpotensi terkena ledakan dari bomb aktif.
    public Set<Position> getDangerTiles() {
        Set<Position> danger = new LinkedHashSet<>();
        for (Bomb b : bombs) {
            if (b.isActive()) {
                danger.addAll(calculator.compute(b.getPosition(), b.getBlastRange(), b.getType(), map).tiles());
            }
        }
        return danger;
    }

    public void update(double dt) {
        for (Bomb b : List.copyOf(bombs)) b.update(dt);
        advanceSlidingBombs(dt);
        for (Explosion e : List.copyOf(explosions)) e.update(dt);
        explodeReadyBombs();
        damagePlayers();
        purgeInactive();
    }

    @Override public void reset() {
        bombs.clear();
        explosions.clear();
    }

    public boolean hasBombAt(Position pos) {
        for (Bomb b : bombs) if (b.isActive() && b.getPosition().equals(pos)) return true;
        return false;
    }

    public List<Bomb> getBombs() { return List.copyOf(bombs); }
    public List<Explosion> getExplosions() { return List.copyOf(explosions); }

    // Memproses bomb yang sudah waktunya meledak, termasuk ledakan berantai.
    private void explodeReadyBombs() {
        Deque<Bomb> queue = new ArrayDeque<>();
        for (Bomb b : bombs) if (b.isReadyToExplode()) queue.add(b);
        while (!queue.isEmpty()) {
            Bomb b = queue.poll();
            if (b.isActive()) explode(b, queue);
        }
    }

    // Menghitung area ledakan dan memproses semua efeknya.
    private void explode(Bomb b, Deque<Bomb> queue) {
        BlastArea area = calculator.compute(b.getPosition(), b.getBlastRange(), b.getType(), map);
        b.markExploded();
        b.getOwner().onBombExploded();
        explosions.add(new Explosion(b.getPosition(), b, area));
        for (Position pos : area.destroyedBlocks()) {
            map.removeBlock(pos);
            onBlockDestroyed.accept(pos);
        }
        for (Bomb other : bombs) {
            if (other.isActive() && area.tiles().contains(other.getPosition())) {
                other.trigger();
                queue.add(other);
            }
        }
    }

    // Memberikan damage ke Player yang terkena ledakan aktif.
    private void damagePlayers() {
        for (Explosion e : explosions) {
            if (!e.isActive()) continue;
            for (Player p : players) {
                if (p.isAlive() && e.covers(p.getPosition())) p.takeDamage(e);
            }
        }
    }

    // Menghapus bomb dan ledakan yang sudah tidak aktif.
    private void purgeInactive() {
        bombs.removeIf(b -> !b.isActive());
        explosions.removeIf(e -> !e.isActive());
    }

    // Menggerakkan bomb yang sedang meluncur sampai ada penghalang.
    private void advanceSlidingBombs(double dt) {
        for (Bomb b : bombs) {
            Direction dir = b.getSlideDirection();
            if (!b.isActive() || dir == null || !b.stepDue(dt, SLIDE_STEP_SECONDS)) continue;
            Position next = b.getPosition().step(dir);
            if (!canSlideTo(next)) { b.stopSliding(); continue; }
            b.moveTo(next);
            if (!canSlideTo(next.step(dir))) b.stopSliding();
        }
    }

    // Mengecek apakah tile masih bisa dilewati bomb.
    private boolean canSlideTo(Position pos) {
        return map.isInside(pos) && map.getBlock(pos).isEmpty() && !hasBombAt(pos) && !playerAt(pos);
    }

    private boolean playerAt(Position pos) {
        for (Player p : players) if (p.isAlive() && p.getPosition().equals(pos)) return true;
        return false;
    }
}
