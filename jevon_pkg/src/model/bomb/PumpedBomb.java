
package model.bomb;
import model.Position;
import model.entity.Player;
import model.enums.BombType;

public final class PumpedBomb extends Bomb {
    private static final double FUSE_SECONDS = 4.5;
    private static final int RANGE_BONUS = 2;
    private static final int MAX_RANGE = 7;

    public PumpedBomb(Position at, Player owner) {
        super(
            at,
            owner,
            Math.min(owner.getBlastRange() + RANGE_BONUS, MAX_RANGE),
            FUSE_SECONDS
        );
    }

    @Override
    public BombType getType() {
        return BombType.PUMPED;
    }

    @Override
    public boolean usesFuse() {
        return true;
    }

    @Override
    public int bossDamage() {
        return 2;
    }

    @Override
    public boolean canBreakReinforced() {
        return true;
    }
}
