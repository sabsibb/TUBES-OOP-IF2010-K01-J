import java.io.PrintStream;
import java.util.HashMap;
import java.util.Map;

// gambar game di terminal, yaitu map, HUD, dan layar menu
public class TerminalRenderer implements Renderer {
    private static final String CLEAR = "\033[H\033[2J";

    private final PrintStream out = System.out;
    private final MenuScreen menuScreen;
    // nanti: mapMaker (B03)

    public TerminalRenderer(MenuScreen menu) {
        this.menuScreen = menu;
    }

    @Override
    public void render(Game game) {
        out.print(CLEAR);
        GameState s = game.getGameState();
        if (s == GameState.PLAYING || s == GameState.PAUSED || s == GameState.WIN || s == GameState.LOSE) {
            drawMap(game);
            drawHud(game);
        }
        // nanti: layar MAP_MAKER (B03)
        for (String line : menuScreen.getLines(game)) {
            out.println(line);
        }
        out.flush();
    }

    @Override
    public void close() {
        out.flush();
    }

    private void drawMap(Game game) {
        // nanti: isi setelah Game udah ada getCurrentMap() (nunggu sab)
    }

    private void drawHud(Game game) {
        StringBuilder hud = new StringBuilder();
        hud.append("Waktu: ").append(game.getTimer().getRemainingSeconds()).append(" s");
        // nanti: nyawa dan jenis bomb terpilih dari game.getPlayers() (sabb and jevonn)
        // nanti: skor dari game.getScore() (sab n jevon egein)
        out.println(hud);
        out.println();
    }

    // simbol benda yang menimpa peta, yang ditambah belakangan menang
    private Map<Position, Character> overlay(Game game) {
        Map<Position, Character> over = new HashMap<>();
        // nanti: power up dari game.getPowerUpSpawner() (jevon)
        // nanti: bomb dan ledakan * dari game.getBombSystem() (jevon)
        // nanti: musuh E dan boss B dari game.getEnemyManager() (farrel)
        // nanti: pemain P dari game.getPlayers() (jevon)
        return over;
    }

    // simbol dasar satu tile: block aktif di atas, kalau tidak ada bomb maka memakai simbol tile
    private char symbolAt(GameMap map, Position p) {
        Block b = map.getBlock(p);
        if (b != null && b.isActive()) {
            return b.symbol();
        }
        Tile t = map.getTile(p);
        return (t == null) ? ' ' : t.symbol();
    }
}