package nangorblast.player;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import nangorblast.core.Position;
import nangorblast.enemy.Boss;
import nangorblast.enemy.Enemy;
import nangorblast.engine.Game;
import nangorblast.world.GameMap;

// ngurus semua bomb + ledakan, dipanggil dari thread game-loop aja
public final class BombSystem {

    // batas rantai ledakan per tick biar ga macet
    public static final int MAX_EXPLOSIONS_PER_TICK = 64;

    private static final Logger log = LoggerFactory.getLogger(BombSystem.class);

    private final List<Bomb> bombs = new ArrayList<>();
    private final List<Explosion> explosions = new ArrayList<>();

    public void placeBomb(Player p, Game game) {
        Objects.requireNonNull(p, "player");
        Objects.requireNonNull(game, "game");
        if (!p.canPlaceBomb()) {
            return;
        }
        Position pos = p.getPosition();
        if (hasBombAt(pos) || !game.getCurrentMap().isWalkable(pos)) {
            return;
        }
        BombType type = p.getSelectedBombType();
        if (type == BombType.REMOTE && !p.hasRemoteDetonator()) {
            return;
        }
        bombs.add(Bomb.create(type, p, pos));
        p.onBombPlaced();
    }

    public void cycleBombType(Player p) {
        Objects.requireNonNull(p, "player").cycleBombType();
    }

    // ledakin semua remote bomb punya pemain ini
    public void detonate(Player p) {
        Objects.requireNonNull(p, "player");
        int count = 0;
        for (Bomb b : bombs) {
            if (b.isActive() && b.getOwner() == p && b.getType() == BombType.REMOTE) {
                b.trigger();
                count++;
            }
        }
        if (count == 0) {
            log.debug("detonate P{} diabaikan, tidak ada Remote Bomb aktif", p.getIndex() + 1);
        }
    }

    // bomb kick: bomb di depan pemain meluncur searah hadapnya
    public void kick(Player p, Game game) {
        Objects.requireNonNull(p, "player");
        Objects.requireNonNull(game, "game");
        if (!p.isAlive() || p.isWaitingRespawn()) {
            return;
        }
        Position front = p.getPosition().step(p.getDirection());
        for (Bomb b : bombs) {
            if (b.isActive() && !b.isSliding() && b.getPosition().equals(front)) {
                b.startSliding(p.getDirection());
                return;
            }
        }
    }

    public void update(double dt, Game game) {
        Objects.requireNonNull(game, "game");
        GameMap map = game.getCurrentMap();

        for (Explosion e : explosions) {
            e.update(dt);
        }
        explosions.removeIf(e -> !e.isActive());

        for (Bomb b : bombs) {
            b.update(dt);
        }
        slideBombs(game);

        // bomb yang meluncur masuk ke ledakan ikut meledak
        for (Explosion e : explosions) {
            triggerBombsIn(e);
        }
        explodeReadyBombs(map);
        applyDamage(game);

        bombs.removeIf(b -> !b.isActive());
    }

    private void slideBombs(Game game) {
        GameMap map = game.getCurrentMap();
        for (Bomb b : bombs) {
            while (b.isActive() && b.takeSlideStep()) {
                Position next = b.getPosition().step(b.getSlidingDirection());
                if (isBlockedForSlide(next, map, game)) {
                    b.stopSliding();
                    break;
                }
                b.moveTo(next);
            }
        }
    }

    private boolean isBlockedForSlide(Position next, GameMap map, Game game) {
        if (!map.isWalkable(next) || hasBombAt(next) || game.getEnemyManager().isOccupied(next)) {
            return true;
        }
        for (Player p : game.getPlayers()) {
            if (p.isAlive() && p.getPosition().equals(next)) {
                return true;
            }
        }
        return false;
    }

    private void explodeReadyBombs(GameMap map) {
        Deque<Bomb> queue = new ArrayDeque<>();
        for (Bomb b : bombs) {
            if (b.shouldExplode()) {
                queue.add(b);
            }
        }
        int made = 0;
        while (!queue.isEmpty() && made < MAX_EXPLOSIONS_PER_TICK) {
            Bomb b = queue.poll();
            if (!b.isActive()) {
                continue; // udah meledak duluan
            }
            b.markExploded();
            b.getOwner().onBombFinished();
            Explosion e = Explosion.from(b, map);
            explosions.add(e);
            made++;
            for (Bomb other : bombs) {
                if (other.isActive() && e.covers(other.getPosition())) {
                    other.trigger();
                    queue.add(other);
                }
            }
        }
        if (!queue.isEmpty()) {
            log.warn("rantai ledakan dipotong di {} ledakan, sisanya lanjut tick berikutnya", made);
        }
    }

    private void triggerBombsIn(Explosion e) {
        for (Bomb b : bombs) {
            if (b.isActive() && e.covers(b.getPosition())) {
                b.trigger();
            }
        }
    }

    // pemilik bomb juga bisa kena. musuh cuma kena sekali per ledakan
    private void applyDamage(Game game) {
        for (Explosion e : explosions) {
            for (Player p : game.getPlayers()) {
                if (p.isAlive() && e.covers(p.getPosition())) {
                    p.takeDamage(e);
                }
            }
            for (Enemy enemy : enemiesAndBoss(game)) {
                if (enemy.isActive() && e.covers(enemy.getPosition()) && e.markHit(enemy)) {
                    enemy.takeDamage(e.getDamage());
                }
            }
        }
    }

    // boss disimpan terpisah dari musuh biasa di EnemyManager, jadi harus ditambah sendiri
    private List<Enemy> enemiesAndBoss(Game game) {
        List<Enemy> all = new ArrayList<>(game.getEnemyManager().getEnemies());
        Boss boss = game.getEnemyManager().getCurrentBoss();
        if (boss != null) {
            all.add(boss);
        }
        return all;
    }

    public boolean hasBombAt(Position p) {
        for (Bomb b : bombs) {
            if (b.isActive() && b.getPosition().equals(p)) {
                return true;
            }
        }
        return false;
    }

    public List<Bomb> getBombs() {
        return Collections.unmodifiableList(new ArrayList<>(bombs));
    }

    public List<Explosion> getExplosions() {
        return Collections.unmodifiableList(new ArrayList<>(explosions));
    }

    // buat renderer gambar '*'
    public Set<Position> getExplosionTiles() {
        Set<Position> all = new LinkedHashSet<>();
        for (Explosion e : explosions) {
            if (e.isActive()) {
                all.addAll(e.getTiles());
            }
        }
        return all;
    }
}
