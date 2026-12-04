package nangorblast.engine.command;

import nangorblast.engine.Game;

public final class PauseCommand implements Command {

    @Override
    public void execute(Game game) {
        game.pause();
    }

    @Override
    public String toString() {
        return "Pause";
    }
}
