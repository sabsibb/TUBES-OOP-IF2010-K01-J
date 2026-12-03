package nangorblast.engine.command;

import nangorblast.engine.Game;

public final class DetonateCommand implements Command {

    private final int playerIndex;

    public DetonateCommand(int playerIndex) {
        this.playerIndex = PlayerCommands.checkIndex(playerIndex);
    }

    @Override
    public void execute(Game game) {
        game.detonate(playerIndex);
    }

    @Override
    public String toString() {
        return "Detonate[p" + (playerIndex + 1) + "]";
    }
}
