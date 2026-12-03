package nangorblast.player;

import nangorblast.core.Position;

public class PumpedBomb extends Bomb {

    public static final double FUSE = 4.5;
    public static final int EXTRA_RANGE = 2;
    public static final int MAX_RANGE = 7;

    public PumpedBomb(Player owner, Position position) {
        super(owner, position, FUSE, Math.min(MAX_RANGE, owner.getBlastRange() + EXTRA_RANGE));
    }

    @Override
    public BombType getType() {
        return BombType.PUMPED;
    }

    @Override
    public int getDamage() {
        return 2;
    }
}
