package nangorblast.player;

import java.util.Objects;

import nangorblast.core.Direction;
import nangorblast.core.Entity;
import nangorblast.core.Position;

// induk 3 jenis bomb, bedanya cuma di fuse, range, sama damage
public abstract class Bomb extends Entity {

    public static final double KICK_SPEED = 8.0; // tile/detik

    private final Player owner;
    private final int blastRange;
    private double fuseTime;
    private boolean triggered;
    private Direction sliding;
    private double slideTimer;

    // range dikunci pas dipasang, kena fire up setelahnya ga ngaruh
    protected Bomb(Player owner, Position position, double fuseTime, int blastRange) {
        super(position);
        this.owner = Objects.requireNonNull(owner, "owner");
        if (blastRange < 1) {
            throw new IllegalArgumentException("blastRange minimal 1, dapat " + blastRange);
        }
        this.fuseTime = fuseTime;
        this.blastRange = blastRange;
    }

    // bikin bomb sesuai jenis yang lagi dipilih
    public static Bomb create(BombType type, Player owner, Position position) {
        Objects.requireNonNull(type, "type");
        return switch (type) {
            case NORMAL -> new NormalBomb(owner, position);
            case PUMPED -> new PumpedBomb(owner, position);
            case REMOTE -> new RemoteBomb(owner, position);
        };
    }

    public abstract BombType getType();

    public abstract int getDamage();

    protected boolean usesFuse() {
        return true;
    }

    @Override
    public void update(double dt) {
        if (!isActive()) {
            return;
        }
        if (usesFuse()) {
            fuseTime = Math.max(0, fuseTime - dt);
        }
        if (sliding != null) {
            slideTimer += dt;
        }
    }

    // kena rantai ledakan / detonate
    void trigger() {
        triggered = true;
    }

    boolean shouldExplode() {
        return isActive() && (triggered || (usesFuse() && fuseTime <= 0));
    }

    void markExploded() {
        setActive(false);
        sliding = null;
    }

    void startSliding(Direction d) {
        sliding = Objects.requireNonNull(d, "direction");
        slideTimer = 0;
    }

    void stopSliding() {
        sliding = null;
    }

    boolean takeSlideStep() {
        double interval = 1.0 / KICK_SPEED;
        if (sliding == null || slideTimer < interval) {
            return false;
        }
        slideTimer -= interval;
        return true;
    }

    void moveTo(Position p) {
        setPosition(p);
    }

    public Player getOwner() {
        return owner;
    }

    public int getBlastRange() {
        return blastRange;
    }

    public double getFuseTime() {
        return fuseTime;
    }

    public Direction getSlidingDirection() {
        return sliding;
    }

    public boolean isSliding() {
        return sliding != null;
    }

    public char symbol() {
        return getType().symbol();
    }
}
