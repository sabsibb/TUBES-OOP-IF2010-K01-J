package nangorblast.engine.command;

import nangorblast.engine.Game;

/** Satu aksi yang bisa dijalankan pada game. Pola Command. */
@FunctionalInterface
public interface Command {

    void execute(Game game);
}
