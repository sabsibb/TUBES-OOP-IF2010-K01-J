package nangorblast.player;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

import nangorblast.core.Direction;
import nangorblast.core.Entity;
import nangorblast.core.Position;
import nangorblast.world.GameMap;

// objek ledakan ini juga dipakai sebagai source damage, jadi 1 ledakan = 1x damage
public final class Explosion extends Entity {

    public static final double DURATION = 0.5;

    private final Player owner;
    private final BombType bombType;
    private final int blastRange;
    private final int damage;
    private final Set<Position> tiles;
    private final Set<Object> alreadyHit = new HashSet<>();
    private double timeLeft = DURATION;

    private Explosion(Bomb bomb, Set<Position> tiles) {
        super(bomb.getPosition());
        this.owner = bomb.getOwner();
        this.bombType = bomb.getType();
        this.blastRange = bomb.getBlastRange();
        this.damage = bomb.getDamage();
        this.tiles = Collections.unmodifiableSet(tiles);
    }

    // nyebar 4 arah, stop di block (blocknya ga ikut jadi area), gate tutup, atau ujung map
    public static Explosion from(Bomb bomb, GameMap map) {
        Objects.requireNonNull(bomb, "bomb");
        Objects.requireNonNull(map, "map");
        Set<Position> area = new LinkedHashSet<>();
        area.add(bomb.getPosition());
        for (Direction d : Direction.values()) {
            Position cur = bomb.getPosition();
            for (int i = 0; i < bomb.getBlastRange(); i++) {
                cur = cur.step(d);
                if (!map.inBounds(cur)) {
                    break;
                }
                if (map.getBlock(cur) != null && map.getBlock(cur).isActive()) {
                    map.hitBlock(cur, bomb.getType());
                    break;
                }
                if (map.blocksExplosion(cur)) {
                    break;
                }
                area.add(cur);
            }
        }
        return new Explosion(bomb, area);
    }

    @Override
    public void update(double dt) {
        if (!isActive()) {
            return;
        }
        timeLeft -= dt;
        if (timeLeft <= 0) {
            setActive(false);
        }
    }

    public boolean covers(Position p) {
        return isActive() && tiles.contains(p);
    }

    boolean markHit(Object target) {
        return alreadyHit.add(target);
    }

    public Set<Position> getTiles() {
        return tiles;
    }

    public Player getOwner() {
        return owner;
    }

    public BombType getBombType() {
        return bombType;
    }

    public int getBlastRange() {
        return blastRange;
    }

    public int getDamage() {
        return damage;
    }

    public double getTimeLeft() {
        return Math.max(0, timeLeft);
    }
}
