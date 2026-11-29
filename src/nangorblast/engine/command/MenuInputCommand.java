package nangorblast.engine.command;

import java.util.Objects;

import nangorblast.engine.Game;
import nangorblast.ui.MenuAction;
import nangorblast.ui.MenuScreen;

/**
 * Tombol di luar gameplay (menu, pause, layar hasil, Map Maker) diteruskan ke MenuScreen.
 * MenuScreen yang menafsirkan, Game yang menjalankan hasilnya.
 */
public final class MenuInputCommand implements Command {

    private final char key;
    private final MenuScreen menuScreen;

    public MenuInputCommand(char key, MenuScreen menuScreen) {
        this.key = key;
        this.menuScreen = Objects.requireNonNull(menuScreen, "menuScreen");
    }

    @Override
    public void execute(Game game) {
        MenuAction action = menuScreen.handleKey(key, game.getGameState());
        game.applyMenuAction(Objects.requireNonNullElse(action, MenuAction.NONE));
    }

    @Override
    public String toString() {
        return "MenuInput[" + (Character.isISOControl(key) ? "0x" + Integer.toHexString(key) : key) + "]";
    }
}
