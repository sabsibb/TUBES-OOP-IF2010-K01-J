package nangorblast.player;

import nangorblast.core.Position;

// ga ada fuse, meledak kalau di-detonate atau kena ledakan lain
public class RemoteBomb extends Bomb {

    public RemoteBomb(Player owner, Position position) {
        super(owner, position, Double.POSITIVE_INFINITY, owner.getBlastRange());
    }

    @Override
    public BombType getType() {
        return BombType.REMOTE;
    }

    @Override
    protected boolean usesFuse() {
        return false;
    }

    @Override
    public int getDamage() {
        return 1;
    }
}
