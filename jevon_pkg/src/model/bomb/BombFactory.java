package model.bomb;
import model.Position;
import model.entity.Player;
import model.enums.BombType;

// Factory: satu-satunya tempat percabangan jenis bomb. 
public final class BombFactory {
    private BombFactory() { }
    public static Bomb create(BombType t, Position at, Player owner) {
        return switch (t) {
            case NORMAL -> new NormalBomb(at, owner);
            case PUMPED -> new PumpedBomb(at, owner);
            case REMOTE -> new RemoteBomb(at, owner);
        };
    }
}
