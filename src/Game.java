// pintu utama game, baru state dan timer
public class Game implements Updatable, Resettable {
    private final GameTimer timer = new GameTimer();
    private GameState gameState = GameState.MENU;
    private boolean exitRequested = false;

    // nanti: atribut lain (peta, player, bomb, musuh, skor)

    @Override
    public void update(double dt) {
        if (gameState != GameState.PLAYING) {
            return;
        }
        timer.update(dt);
        checkEnd();
        // nanti: update player, bomb, musuh, peta
    }

    @Override
    public void reset() {
        // nanti: buat ulang dari file peta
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

    // sementara, buat coba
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
        // nanti: cek menang dan kalah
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
