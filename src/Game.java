/**
 * Pintu utama ke seluruh permainan (Facade). Command hanya memanggil method di sini.
 * Kerangka M1: baru state dan timer. Player, peta, bomb, dan musuh ditambahkan
 * setelah kelas milik Kei, Jevon, dan Farrel tersedia.
 */
public class Game implements Updatable, Resettable {
    private final GameTimer timer = new GameTimer();
    private GameState gameState = GameState.MENU;
    private boolean exitRequested = false;

    // TODO: currentMap, players, enemyManager, bombSystem, powerUpSpawner, score, highScoreBoard,
    //       playerCount, mapPath, errorMessage (menyusul sesuai class diagram A)

    @Override
    public void update(double dt) {
        if (gameState != GameState.PLAYING) {
            return;
        }
        timer.update(dt);
        checkEnd();
        // TODO: player, bomb, enemy, map (urutan dikonfirmasi di sesi kerangka)
    }

    @Override
    public void reset() {
        // TODO: buat ulang semua objek dari file peta (startNewGame)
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

    /** Sementara: memulai permainan tanpa peta, supaya state dan timer bisa dicoba. */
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
        // TODO: menang (musuh dan boss kalah, player di pintu keluar) dan kalah (nyawa habis)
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
