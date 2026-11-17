/**
 * Pintu utama permainan. Command cukup memanggil method di sini.
 * Kerangka M1: baru state dan timer. Player, peta, bomb, dan musuh menyusul
 * setelah kelas Kei, Jevon, dan Farrel ada.
 */
public class Game implements Updatable, Resettable {
    private final GameTimer timer = new GameTimer();
    private GameState gameState = GameState.MENU;
    private boolean exitRequested = false;

    // TODO: currentMap, players, enemyManager, bombSystem, powerUpSpawner, score,
    //       highScoreBoard, playerCount, mapPath, errorMessage (lihat class diagram A)

    @Override
    public void update(double dt) {
        if (gameState != GameState.PLAYING) {
            return;
        }
        timer.update(dt);
        checkEnd();
        // TODO: player, bomb, enemy, map
    }

    @Override
    public void reset() {
        // TODO: buat ulang semua objek dari file peta
        timer.reset();
        gameState = GameState.PLAYING;
    }

    public void pause() {
        if (gameState == GameState.PLAYING) {
            gameState = GameState.PAUSED;
        } else if (gameState == GameState.PAUSED) {
            gameState = GameState.PLAYING;
        }
    }

    /** Sementara: mulai game tanpa peta, buat coba state dan timer. */
    public void startForTesting() {
        timer.reset();
        gameState = GameState.PLAYING;
    }

    public void requestExit() {
        exitRequested = true;
    }

    private void checkEnd() {
        if (timer.isExpired()) {
            gameState = GameState.LOSE;
        }
        // TODO: kondisi menang dan kalah (nyawa habis)
    }

    public GameState getGameState() {
        return gameState;
    }

    public GameTimer getTimer() {
        return timer;
    }

    public boolean isExitRequested() {
        return exitRequested;
    }
}
