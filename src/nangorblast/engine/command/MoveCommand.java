package nangorblast.engine.command;

import java.util.Objects;

import nangorblast.core.Direction;
import nangorblast.engine.Game;

public final class MoveCommand implements Command {

    private final int playerIndex;
    private final Direction direction;

    public MoveCommand(int playerIndex, Direction direction) {
        this.playerIndex = PlayerCommands.checkIndex(playerIndex);
        this.direction = Objects.requireNonNull(direction, "direction");
    }

    @Override
    public void execute(Game game) {
        game.movePlayer(playerIndex, direction);
    }

    @Override
    public String toString() {
        return "Move[p" + (playerIndex + 1) + " " + direction + "]";
    }
}
