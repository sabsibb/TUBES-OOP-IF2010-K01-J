package nangorblast.engine.command;

import nangorblast.engine.Game;

public final class PlaceBombCommand implements Command {

    private final int playerIndex;

    public PlaceBombCommand(int playerIndex) {
        this.playerIndex = PlayerCommands.checkIndex(playerIndex);
    }

    @Override
    public void execute(Game game) {
        game.placeBomb(playerIndex);
    }

    @Override
    public String toString() {
        return "PlaceBomb[p" + (playerIndex + 1) + "]";
    }
}
