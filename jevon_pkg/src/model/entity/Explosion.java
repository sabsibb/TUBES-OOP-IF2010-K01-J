
package model.entity;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import model.Position;
import model.bomb.BlastArea;
import model.bomb.Bomb;
import model.enums.BombType;

// Menyimpan informasi ledakan selama masih aktif di area yang terkena.
public final class Explosion extends Entity {
    private static final double DURATION_SECONDS = 0.5;

    private final Player owner;
    private final BombType bombType;
    private final int blastRange;
    private double duration;
    private final Set<Position> tiles;
    private final int bossDamage;
    private final boolean breaksReinforced;

    public Explosion(Position center, Bomb b, BlastArea area) {
        super(center);
        this.owner = b.getOwner();
        this.bombType = b.getType();
        this.blastRange = b.getBlastRange();
        this.duration = DURATION_SECONDS;
        this.tiles = Collections.unmodifiableSet(new LinkedHashSet<>(area.tiles()));
        this.bossDamage = b.bossDamage();
        this.breaksReinforced = b.canBreakReinforced();
    }

    @Override
    public void update(double dt) {
        if (!isActive()) {
            return;
        }

        duration = Math.max(0, duration - dt);

        if (duration <= 0) {
            setActive(false);
        }
    }

    public boolean covers(Position p) {
        return isActive() && tiles.contains(p);
    }

    public Set<Position> getTiles() {
        return tiles;
    }

    public Player getOwner() {
        return owner;
    }

    public int getBossDamage() {
        return bossDamage;
    }

    public boolean canBreakReinforced() {
        return breaksReinforced;
    }
}
