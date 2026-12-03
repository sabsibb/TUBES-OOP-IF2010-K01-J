package nangorblast.engine.command;

import nangorblast.engine.Game;

public final class SelectBombCommand implements Command {

    private final int playerIndex;

    public SelectBombCommand(int playerIndex) {
        this.playerIndex = PlayerCommands.checkIndex(playerIndex);
    }

    @Override
    public void execute(Game game) {
        game.selectBomb(playerIndex);
    }

    @Override
    public String toString() {
        return "SelectBomb[p" + (playerIndex + 1) + "]";
    }
}
