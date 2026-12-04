package nangorblast.engine.command;

import nangorblast.engine.Game;

/** Validasi kecil yang dipakai bareng oleh command milik pemain. */
final class PlayerCommands {

    private PlayerCommands() {
    }

    static int checkIndex(int playerIndex) {
        if (playerIndex < 0 || playerIndex >= Game.MAX_PLAYERS) {
            throw new IllegalArgumentException(
                    "index pemain harus 0.." + (Game.MAX_PLAYERS - 1) + ", dapat " + playerIndex);
        }
        return playerIndex;
    }
}
