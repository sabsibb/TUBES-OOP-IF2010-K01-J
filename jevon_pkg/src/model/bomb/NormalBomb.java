
package model.bomb;

import model.Position;
import model.entity.Player;
import model.enums.BombType;

public final class NormalBomb extends Bomb {
    private static final double FUSE_SECONDS = 3.0;
    public NormalBomb(Position at, Player owner) {
        super(at, owner, owner.getBlastRange(), FUSE_SECONDS);
    }

    @Override
    public BombType getType() {
        return BombType.NORMAL;
    }

    @Override
    public boolean usesFuse() {
        return true;
    }

    @Override
    public int bossDamage() {
        return 1;
    }

    @Override
    public boolean canBreakReinforced() {
        return false;
    }
}
