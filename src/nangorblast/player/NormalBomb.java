package nangorblast.player;

import nangorblast.core.Position;

public class NormalBomb extends Bomb {

    public static final double FUSE = 3.0;

    public NormalBomb(Player owner, Position position) {
        super(owner, position, FUSE, owner.getBlastRange());
    }

    @Override
    public BombType getType() {
        return BombType.NORMAL;
    }

    @Override
    public int getDamage() {
        return 1;
    }
}
