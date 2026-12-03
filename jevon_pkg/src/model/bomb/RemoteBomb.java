
package model.bomb;
import model.Position;
import model.entity.Player;
import model.enums.BombType;

public final class RemoteBomb extends Bomb {

    public RemoteBomb(Position at, Player owner) {
        super(at, owner, owner.getBlastRange(), 0);
    }

    @Override
    public BombType getType() {
        return BombType.REMOTE;
    }

    @Override
    public boolean usesFuse() {
        return false;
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
