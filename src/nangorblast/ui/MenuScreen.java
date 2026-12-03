package nangorblast.ui;

import java.util.ArrayList;
import java.util.List;

import nangorblast.core.GameState;
import nangorblast.engine.Game;
import nangorblast.engine.KeyMap;
import nangorblast.world.MapLoader;

// isi layar menu, pause, dan akhir permainan, serta membaca pilihan pemain
public class MenuScreen {
    private static final String CUSTOM_MAP_PATH = "config/maps/custom.txt";
    private static final String[] MAIN_OPTIONS = {
        "Start Game",
        "Co-op (2 Players)",
        "Map Maker",
        "Play Custom Map",
        "How to Play",
        "Exit"
    };
    private static final MenuAction[] MAIN_ACTIONS = {
        MenuAction.START_SINGLE,
        MenuAction.START_COOP,
        MenuAction.OPEN_MAP_MAKER,
        MenuAction.PLAY_CUSTOM_MAP,
        MenuAction.NONE,
        MenuAction.EXIT
    };
    private static final int HOW_TO_PLAY_INDEX = 4;
    private static final String[] PAUSE_OPTIONS = {"Resume", "Restart", "Main Menu"};
    private static final MenuAction[] PAUSE_ACTIONS = {MenuAction.RESUME, MenuAction.RESTART, MenuAction.BACK_TO_MENU};
    private static final String[] RESULT_OPTIONS = {"Play Again", "Main Menu", "Exit"};
    private static final MenuAction[] RESULT_ACTIONS = {MenuAction.RESTART, MenuAction.BACK_TO_MENU, MenuAction.EXIT};

    private final MapMaker mapMaker = new MapMaker(MapLoader.createDefault());
    private MenuPage page = MenuPage.MAIN;
    private int selected = 0;
    private String inputError;

    public MenuScreen() {
    }

    // angka untuk memilih langsung, w/s atau panah untuk geser, Enter untuk memilih
    public MenuAction handleKey(char key, GameState s) {
        char k = Character.toLowerCase(key);
        switch (s) {
            case MENU:
                return handleMenu(k);
            case PAUSED:
                return choose(k, PAUSE_ACTIONS);
            case WIN:
            case LOSE:
                return choose(k, RESULT_ACTIONS);
            case MAP_MAKER:
                return mapMaker.handleKey(k);
            default:
                return MenuAction.NONE;
        }
    }

    private MenuAction handleMenu(char key) {
        if (page != MenuPage.MAIN) {
            if (key == 'b' || key == KeyMap.ESC || key == KeyMap.BACKSPACE) {
                page = MenuPage.MAIN;
                inputError = null;
            } else {
                inputError = "Press b or ESC to go back.";
            }
            return MenuAction.NONE;
        }
        MenuAction a = choose(key, MAIN_ACTIONS);
        boolean picked = inputError == null && (key == KeyMap.ENTER || Character.isDigit(key));
        if (picked && selected == HOW_TO_PLAY_INDEX) {
            page = MenuPage.HOW_TO_PLAY;
        } else if (a == MenuAction.OPEN_MAP_MAKER) {
            mapMaker.open(CUSTOM_MAP_PATH);
        }
        return a;
    }

    private MenuAction choose(char key, MenuAction[] actions) {
        if (selected >= actions.length) {
            selected = 0;
        }
        inputError = null;
        if (key == 'w' || key == KeyMap.ARROW_UP) {
            selected = (selected + actions.length - 1) % actions.length;
            return MenuAction.NONE;
        }
        if (key == 's' || key == KeyMap.ARROW_DOWN) {
            selected = (selected + 1) % actions.length;
            return MenuAction.NONE;
        }
        if (key == KeyMap.ENTER) {
            return pick(actions[selected]);
        }
        if (key >= '1' && key < '1' + actions.length) {
            selected = key - '1';
            return pick(actions[selected]);
        }
        inputError = "Invalid choice. Enter a number from 1 to " + actions.length + ".";
        return MenuAction.NONE;
    }

    // sorotan kembali ke pilihan pertama setiap kali sebuah aksi dijalankan,
    // supaya menu berikutnya (pause, menang, kalah) tidak mewarisi posisi sorotan lama
    private MenuAction pick(MenuAction a) {
        if (a == MenuAction.BACK_TO_MENU || a == MenuAction.RESTART || a == MenuAction.RESUME) {
            page = MenuPage.MAIN;
        }
        if (a != MenuAction.NONE) {
            selected = 0;
        }
        return a;
    }

    public List<String> getLines(Game game) {
        List<String> lines;
        switch (game.getGameState()) {
            case MENU:
                if (page == MenuPage.HOW_TO_PLAY) {
                    lines = howToPlayLines();
                } else {
                    lines = mainMenuLines();
                }
                game.getErrorMessage().ifPresent(msg -> {
                    lines.add("");
                    lines.add("The custom map is invalid: " + msg);
                });
                break;
            case PAUSED:
                lines = pauseLines();
                break;
            case WIN:
            case LOSE:
                lines = resultLines(game);
                break;
            case MAP_MAKER:
                lines = mapMakerLines();
                break;
            default:
                lines = new ArrayList<>();
                break;
        }
        if (inputError != null) {
            lines.add("");
            lines.add("! " + inputError);
        }
        return lines;
    }

    private List<String> mainMenuLines() {
        List<String> lines = new ArrayList<>();
        lines.add("=== NANGOR BLAST ===");
        lines.add("Beneath Nangor Falls, the Black Fortress awakens.");
        lines.add("");
        addOptions(lines, MAIN_OPTIONS);
        lines.add("");
        lines.add("Choose with a number, or w/s then Enter.");
        return lines;
    }

    private List<String> pauseLines() {
        List<String> lines = new ArrayList<>();
        lines.add("=== PAUSED ===");
        addOptions(lines, PAUSE_OPTIONS);
        return lines;
    }

    private List<String> resultLines(Game game) {
        List<String> lines = new ArrayList<>();
        lines.add(game.getGameState() == GameState.WIN ? "=== YOU WIN ===" : "=== GAME OVER ===");
        lines.add("Final score: " + game.getScore().getValue());
        lines.add("");
        addOptions(lines, RESULT_OPTIONS);
        return lines;
    }

    private List<String> mapMakerLines() {
        List<String> lines = new ArrayList<>();
        lines.add("=== MAP MAKER ===   brush: " + mapMaker.getBrush());
        lines.add("move: w a s d / arrows   place: space / Enter");
        lines.add("next brush: e   save: f   route: r   save and play: p");
        lines.add("leave: ESC");
        lines.add("brushes: . # D P E B X S G L");
        if (mapMaker.getMessage() != null) {
            lines.add("");
            lines.add(mapMaker.getMessage());
        }
        return lines;
    }

    private List<String> howToPlayLines() {
        List<String> lines = new ArrayList<>();
        lines.add("=== HOW TO PLAY ===");
        lines.add("Demons rule the Black Fortress.");
        lines.add("Defeat all five, beat Cerberus");
        lines.add("and Altair, then escape through");
        lines.add("the exit (X) within 300 s.");
        lines.add("");
        lines.add("Player 1: w a s d, b, e, q, f");
        lines.add("Player 2: i j k l or arrows, n, m, u, o");
        lines.add("(move, bomb, switch bomb,");
        lines.add("detonate, kick)");
        lines.add("Pause: p or ESC");
        lines.add("");
        lines.add("Step on a switch (S) to open");
        lines.add("every gate (G) and turn off the");
        lines.add("lasers (L) for 6 seconds.");
        lines.add("");
        lines.add("b: back");
        return lines;
    }

    public MapMaker getMapMaker() {
        return mapMaker;
    }

    // kalau sorotan tersisa dari menu lain dan melebihi jumlah pilihan, sorot pilihan pertama
    private void addOptions(List<String> lines, String[] options) {
        int shown = (selected < options.length) ? selected : 0;
        for (int i = 0; i < options.length; i++) {
            String mark = (i == shown) ? "> " : "  ";
            lines.add(mark + (i + 1) + ". " + options[i]);
        }
    }
}