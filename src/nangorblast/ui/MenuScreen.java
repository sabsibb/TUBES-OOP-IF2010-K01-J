package nangorblast.ui;

import java.util.ArrayList;
import java.util.List;

import nangorblast.core.GameState;
import nangorblast.engine.Game;
import nangorblast.engine.KeyMap;
import nangorblast.engine.ScoreEntry;
import nangorblast.world.MapLoader;

// isi layar menu, pause, dan akhir permainan, serta membaca pilihan pemain
public class MenuScreen {
    private static final String CUSTOM_MAP_PATH = "config/maps/custom.txt";
    private static final String[] MAIN_OPTIONS = {
        "Start Game",
        "Start Game (2 pemain)",
        "Map Maker",
        "Main di peta buatan sendiri",
        "How to Play",
        "Skor tertinggi",
        "Exit"
    };
    private static final MenuAction[] MAIN_ACTIONS = {
        MenuAction.START_SINGLE,
        MenuAction.START_COOP,
        MenuAction.OPEN_MAP_MAKER,
        MenuAction.PLAY_CUSTOM_MAP,
        MenuAction.NONE,
        MenuAction.NONE,
        MenuAction.EXIT
    };
    private static final int HOW_TO_PLAY_INDEX = 4;
    private static final int HIGH_SCORES_INDEX = 5;
    private static final String[] PAUSE_OPTIONS = {"Lanjutkan", "Restart", "Kembali ke menu utama"};
    private static final MenuAction[] PAUSE_ACTIONS = {MenuAction.RESUME, MenuAction.RESTART, MenuAction.BACK_TO_MENU};
    private static final String[] RESULT_OPTIONS = {"Main lagi", "Kembali ke menu utama", "Exit"};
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
                inputError = "Tekan b atau ESC untuk kembali ke menu utama.";
            }
            return MenuAction.NONE;
        }
        MenuAction a = choose(key, MAIN_ACTIONS);
        boolean picked = inputError == null && (key == KeyMap.ENTER || Character.isDigit(key));
        if (picked && selected == HOW_TO_PLAY_INDEX) {
            page = MenuPage.HOW_TO_PLAY;
        } else if (picked && selected == HIGH_SCORES_INDEX) {
            page = MenuPage.HIGH_SCORES;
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
        inputError = "Pilihan tidak valid, masukkan angka 1-" + actions.length + ".";
        return MenuAction.NONE;
    }

    private MenuAction pick(MenuAction a) {
        if (a == MenuAction.BACK_TO_MENU || a == MenuAction.RESTART || a == MenuAction.RESUME) {
            page = MenuPage.MAIN;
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
                } else if (page == MenuPage.HIGH_SCORES) {
                    lines = highScoreLines(game);
                } else {
                    lines = mainMenuLines();
                }
                game.getErrorMessage().ifPresent(msg -> {
                    lines.add("");
                    lines.add("Peta tidak bisa dimuat: " + msg);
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
        lines.add("Black Fortress");
        lines.add("");
        addOptions(lines, MAIN_OPTIONS);
        lines.add("");
        lines.add("Pilih dengan angka, atau w/s lalu Enter.");
        return lines;
    }

    private List<String> pauseLines() {
        List<String> lines = new ArrayList<>();
        lines.add("=== PAUSE ===");
        addOptions(lines, PAUSE_OPTIONS);
        return lines;
    }

    private List<String> resultLines(Game game) {
        List<String> lines = new ArrayList<>();
        lines.add(game.getGameState() == GameState.WIN ? "=== KAMU MENANG ===" : "=== KAMU KALAH ===");
        // nanti: skor akhir dari game.getScore() (Jevon)
        if (game.isNewHighScore()) {
            lines.add("Skor baru masuk papan skor tertinggi!");
        }
        lines.add("");
        addOptions(lines, RESULT_OPTIONS);
        return lines;
    }

    private List<String> highScoreLines(Game game) {
        List<String> lines = new ArrayList<>();
        lines.add("=== SKOR TERTINGGI ===");
        List<ScoreEntry> entries = game.getHighScoreBoard().getEntries();
        if (entries.isEmpty()) {
            lines.add("Belum ada skor.");
        }
        for (int i = 0; i < entries.size(); i++) {
            ScoreEntry e = entries.get(i);
            lines.add((i + 1) + ". " + e.score() + " (" + e.playerCount() + " pemain, " + e.date() + ")");
        }
        lines.add("");
        lines.add("b: kembali");
        return lines;
    }

    private List<String> mapMakerLines() {
        List<String> lines = new ArrayList<>();
        lines.add("=== MAP MAKER ===   brush: " + mapMaker.getBrush());
        lines.add("geser: w a s d / panah   pasang: spasi / Enter");
        lines.add("ganti brush: e   simpan: f   simpan lalu main: p");
        lines.add("keluar: ESC");
        lines.add("brush: . # D P E B X S G L");
        if (mapMaker.getMessage() != null) {
            lines.add("");
            lines.add(mapMaker.getMessage());
        }
        return lines;
    }

    private List<String> howToPlayLines() {
        List<String> lines = new ArrayList<>();
        lines.add("=== HOW TO PLAY ===");
        lines.add("Tujuan: kalahkan semua musuh, Cerberus, dan Altair,");
        lines.add("lalu capai pintu keluar (X) sebelum waktu 300 detik habis.");
        lines.add("");
        lines.add("Pemain 1: w a s d gerak, b pasang bomb, e ganti bomb,");
        lines.add("          q ledakkan, f tendang");
        lines.add("Pemain 2: i j k l / panah gerak, n pasang bomb,");
        lines.add("          m ganti bomb, u ledakkan, o tendang");
        lines.add("Pause: p atau ESC");
        lines.add("");
        lines.add("Injak switch (S) untuk membuka gate (G) dan mematikan");
        lines.add("laser (L) selama 6 detik.");
        lines.add("");
        lines.add("b: kembali");
        return lines;
    }

    public MapMaker getMapMaker() {
        return mapMaker;
    }

    private void addOptions(List<String> lines, String[] options) {
        for (int i = 0; i < options.length; i++) {
            String mark = (i == selected) ? "> " : "  ";
            lines.add(mark + (i + 1) + ". " + options[i]);
        }
    }
}