import java.util.ArrayList;
import java.util.List;

// isi layar menu, pause, dan akhir permainan, serta membaca pilihan pemain
public class MenuScreen {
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
    private static final String[] PAUSE_OPTIONS = {"Lanjutkan", "Restart", "Kembali ke menu utama"};
    private static final MenuAction[] PAUSE_ACTIONS = {MenuAction.RESUME, MenuAction.RESTART, MenuAction.MAIN_MENU};
    private static final String[] RESULT_OPTIONS = {"Main lagi", "Kembali ke menu utama", "Exit"};
    private static final MenuAction[] RESULT_ACTIONS = {MenuAction.RESTART, MenuAction.MAIN_MENU, MenuAction.EXIT};

    private MenuPage page = MenuPage.MAIN;
    private int selected = 0;
    private String inputError;

    public MenuScreen() {
    }

    // angka untuk memilih langsung, w/s untuk geser, e untuk memilih yang ditandai
    public MenuAction handleKey(char key, GameState s) {
        switch (s) {
            case MENU:
                return handleMenu(key);
            case PAUSED:
                return choose(key, PAUSE_ACTIONS);
            case WIN:
            case LOSE:
                return choose(key, RESULT_ACTIONS);
            default:
                return MenuAction.NONE;
        }
    }

    private MenuAction handleMenu(char key) {
        if (page != MenuPage.MAIN) {
            if (key == 'b') {
                page = MenuPage.MAIN;
                inputError = null;
            } else {
                inputError = "Tekan b untuk kembali ke menu utama.";
            }
            return MenuAction.NONE;
        }
        MenuAction a = choose(key, MAIN_ACTIONS);
        boolean picked = inputError == null && (key == 'e' || Character.isDigit(key));
        if (picked && selected == 4) {
            page = MenuPage.HOW_TO_PLAY;
        } else if (picked && selected == 5) {
            page = MenuPage.HIGH_SCORES;
        }
        return a;
    }

    private MenuAction choose(char key, MenuAction[] actions) {
        if (selected >= actions.length) {
            selected = 0;
        }
        inputError = null;
        if (key == 'w') {
            selected = (selected + actions.length - 1) % actions.length;
            return MenuAction.NONE;
        }
        if (key == 's') {
            selected = (selected + 1) % actions.length;
            return MenuAction.NONE;
        }
        if (key == 'e') {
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
        if (a == MenuAction.MAIN_MENU || a == MenuAction.RESTART || a == MenuAction.RESUME) {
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
                // nanti: tampilkan game.getErrorMessage() kalau peta gagal dimuat (nunggu sabbb)
                break;
            case PAUSED:
                lines = pauseLines();
                break;
            case WIN:
            case LOSE:
                lines = resultLines(game);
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
        lines.add("Pilih dengan angka, atau w/s lalu e.");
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
        // nanti: skor akhir dari game.getScore() (nunggu sab dan jevon)
        lines.add("");
        addOptions(lines, RESULT_OPTIONS);
        return lines;
    }

    private List<String> highScoreLines(Game game) {
        List<String> lines = new ArrayList<>();
        lines.add("=== SKOR TERTINGGI ===");
        // nanti: daftar skor dari game.getHighScoreBoard() (nunggu sabbb)
        lines.add("");
        lines.add("b: kembali");
        return lines;
    }

    private List<String> howToPlayLines() {
        List<String> lines = new ArrayList<>();
        lines.add("=== HOW TO PLAY ===");
        lines.add("Tujuan: kalahkan semua musuh, Cerberus, dan Altair,");
        lines.add("lalu capai pintu keluar (X) sebelum waktu 300 detik habis.");
        lines.add("");
        lines.add("Kontrol:");
        // nanti: samain sama KeyMap dari Sab
        lines.add("  w a s d  gerak");
        lines.add("  b        pasang bomb");
        lines.add("  e        ganti jenis bomb");
        lines.add("  q        ledakkan remote bomb");
        lines.add("  f        tendang bomb");
        lines.add("  p        pause");
        lines.add("");
        lines.add("Injak switch (S) untuk membuka gate (G) dan mematikan laser (L) selama 6 detik.");
        lines.add("");
        lines.add("b: kembali");
        return lines;
    }

    private void addOptions(List<String> lines, String[] options) {
        for (int i = 0; i < options.length; i++) {
            String mark = (i == selected) ? "> " : "  ";
            lines.add(mark + (i + 1) + ". " + options[i]);
        }
    }
}