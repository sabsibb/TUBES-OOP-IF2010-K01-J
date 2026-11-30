package nangorblast.enemy;

import java.util.function.Predicate;
import nangorblast.core.Position;
import nangorblast.world.Tile;


public class GateTile extends Tile {

    private GateState state = GateState.CLOSED;
    private boolean closePending = false;  

    public GateTile(Position pos) {
        super(pos);
    }

    public Position getPosition() {
        return position;
    }

    public void open() {
        state = GateState.OPEN;
        closePending = false;
    }

    public void requestClose() {
        if (state == GateState.OPEN) {
            closePending = true;
        }
    }

    public void tryClose(Predicate<Position> isOccupied) {
        if (!closePending) {
            return;
        }
        if (isOccupied.test(position)) {
            return;   
        }
        state = GateState.CLOSED;
        closePending = false;
    }

    public boolean isOpen() {
        return state == GateState.OPEN;
    }

    @Override
    public boolean isWalkable() {
        return isOpen();
    }

    @Override
    public boolean blocksExplosion() {
        return !isOpen();
    }

    @Override
    public boolean passableForValidation(boolean switchActive) {
        return switchActive || isOpen();
    }

    @Override
    public char symbol() {
        return isOpen() ? 'g' : 'G';
    }
}
