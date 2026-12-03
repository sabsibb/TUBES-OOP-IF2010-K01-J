package nangorblast.engine;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import nangorblast.core.Direction;
import nangorblast.core.GameState;
import nangorblast.engine.command.Command;
import nangorblast.engine.command.DetonateCommand;
import nangorblast.engine.command.KickCommand;
import nangorblast.engine.command.MenuInputCommand;
import nangorblast.engine.command.MoveCommand;
import nangorblast.engine.command.PauseCommand;
import nangorblast.engine.command.PlaceBombCommand;
import nangorblast.engine.command.SelectBombCommand;
import nangorblast.ui.MenuScreen;

/**
 * Menerjemahkan tombol jadi Command sesuai state game.
 *
 * <pre>
 *            gerak    bom  ganti  ledak  tendang
 * Pemain 1   W A S D   B     E      Q       F
 * Pemain 2   I J K L   N     M      U       O    (atau panah untuk gerak)
 * Pause      P / ESC
 * </pre>
 */
public final class KeyMap {

    public static final char ESC = '\u001b';
    public static final char ENTER = '\n';
    public static final char BACKSPACE = '\b';
    // panah tidak punya karakter, jadi dipinjamkan simbol panah unicode
    public static final char ARROW_UP = '↑';
    public static final char ARROW_DOWN = '↓';
    public static final char ARROW_LEFT = '←';
    public static final char ARROW_RIGHT = '→';

    private static final Command PAUSE = new PauseCommand();

    private final Map<Character, Command> bindings = new HashMap<>();
    private final MenuScreen menuScreen;

    public KeyMap(MenuScreen menuScreen) {
        this.menuScreen = Objects.requireNonNull(menuScreen, "menuScreen");

        bindPlayer(0, "wasd", 'b', 'e', 'q', 'f');
        bindPlayer(1, "ijkl", 'n', 'm', 'u', 'o');
        bindMoves(1, new char[] {ARROW_UP, ARROW_LEFT, ARROW_DOWN, ARROW_RIGHT});

        bind('p', PAUSE);
        bind(ESC, PAUSE);
    }

    public Optional<Command> commandFor(char key, GameState state) {
        Objects.requireNonNull(state, "state");
        char k = Character.toLowerCase(key);

        return switch (state) {
            case PLAYING -> Optional.ofNullable(bindings.get(k));
            case PAUSED -> bindings.get(k) == PAUSE
                    ? Optional.of(PAUSE)
                    : Optional.of(new MenuInputCommand(key, menuScreen));
            case MENU, WIN, LOSE, MAP_MAKER -> Optional.of(new MenuInputCommand(key, menuScreen));
        };
    }

    /** Dipakai halaman How to Play supaya daftar kontrol tidak ditulis ulang. */
    public Map<Character, Command> getBindings() {
        return Collections.unmodifiableMap(bindings);
    }

    private void bindPlayer(int player, String wasd, char bomb, char select, char detonate, char kick) {
        bindMoves(player, wasd.toCharArray());
        bind(bomb, new PlaceBombCommand(player));
        bind(select, new SelectBombCommand(player));
        bind(detonate, new DetonateCommand(player));
        bind(kick, new KickCommand(player));
    }

    // urutan tombol: atas, kiri, bawah, kanan (seperti W A S D)
    private void bindMoves(int player, char[] keys) {
        if (keys.length != 4) {
            throw new IllegalArgumentException("butuh 4 tombol gerak, dapat " + keys.length);
        }
        Direction[] order = {Direction.UP, Direction.LEFT, Direction.DOWN, Direction.RIGHT};
        for (int i = 0; i < order.length; i++) {
            bind(keys[i], new MoveCommand(player, order[i]));
        }
    }

    private void bind(char key, Command command) {
        Command old = bindings.putIfAbsent(Character.toLowerCase(key), command);
        if (old != null) {
            throw new IllegalStateException("tombol '" + key + "' dipakai dua kali: " + old + " dan " + command);
        }
    }
}
