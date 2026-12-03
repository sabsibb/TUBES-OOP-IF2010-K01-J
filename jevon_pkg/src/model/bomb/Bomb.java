package model.bomb;

import model.Position;
import model.entity.Entity;
import model.entity.Player;
import model.enums.BombType;
import model.enums.Direction;

// Class dasar untuk semua jenis bomb. Setiap jenis bomb punya karakteristiknya masing-masing.
public abstract class Bomb extends Entity {
    private final Player owner;
    private double fuseTime;
    private final int blastRange;
    private boolean triggered;
    private Direction slideDirection; // Arah bomb saat ditendang, null berarti tidak bergerak.
    private double slideTimer;

    protected Bomb(Position at, Player owner, int range, double fuse) {
        super(at);
        this.owner = owner;
        this.blastRange = range;
        this.fuseTime = fuse;
    }

    @Override public void update(double dt) {
        if (!isActive() || !usesFuse()) return;
        fuseTime = Math.max(0, fuseTime - dt);
    }

    // Menandai bomb agar bisa langsung meledak pada proses berikutnya.
    public void trigger() { triggered = true; }

    public boolean isReadyToExplode() {
        return isActive() && (triggered || (usesFuse() && fuseTime <= 0));
    }

    public void moveTo(Position p) { setPosition(p); }

    // Mengatur arah gerak bomb ketika ditendang.
    public void kickTo(Direction d) { slideDirection = d; slideTimer = 0; }
    public void stopSliding() { slideDirection = null; slideTimer = 0; }
    public Direction getSlideDirection() { return slideDirection; }

    // Mengecek apakah bomb sudah waktunya berpindah satu tile.
    public boolean stepDue(double dt, double stepSeconds) {
        if (slideDirection == null) return false;
        slideTimer += dt;
        if (slideTimer < stepSeconds) return false;
        slideTimer -= stepSeconds;
        return true;
    }

    public Player getOwner() { return owner; }
    public int getBlastRange() { return blastRange; }

    public abstract BombType getType();
    public abstract boolean usesFuse();
    public abstract int bossDamage();
    public abstract boolean canBreakReinforced();

    // Menonaktifkan bomb setelah selesai meledak.
    void markExploded() { setActive(false); }
}