package nangorblast.engine.command;

import nangorblast.engine.Game;

public final class KickCommand implements Command {

    private final int playerIndex;

    public KickCommand(int playerIndex) {
        this.playerIndex = PlayerCommands.checkIndex(playerIndex);
    }

    @Override
    public void execute(Game game) {
        game.kickBomb(playerIndex);
    }

    @Override
    public String toString() {
        return "Kick[p" + (playerIndex + 1) + "]";
    }
}
