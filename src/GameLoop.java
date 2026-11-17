import java.util.concurrent.BlockingQueue;

/**
 * Thread "game-loop": tiap tick (50 ms) mengambil tombol dari antrean, memperbarui game,
 * lalu (nanti) menggambar. Semua perubahan data permainan terjadi di thread ini,
 * jadi tidak perlu lock.
 */
public class GameLoop implements Runnable {
    private static final long TICK_MILLIS = 50;

    private final Game game;
    private final BlockingQueue<Character> inputQueue;
    private volatile boolean running = false;

    // TODO: renderer (milik Kei) dan keyMap (milik A) menyusul

    public GameLoop(Game game, BlockingQueue<Character> inputQueue) {
        this.game = game;
        this.inputQueue = inputQueue;
    }

    @Override
    public void run() {
        running = true;
        long last = System.nanoTime();
        while (running && !game.isExitRequested()) {
            long now = System.nanoTime();
            double dt = (now - last) / 1_000_000_000.0;
            last = now;

            processInput();
            game.update(dt);
            // TODO: renderer.render(game)

            try {
                Thread.sleep(TICK_MILLIS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void stop() {
        running = false;
    }

    private void processInput() {
        Character key;
        while ((key = inputQueue.poll()) != null) {
            // TODO: keyMap.commandFor(key, game.getGameState()).ifPresent(c -> c.execute(game));
            System.out.println("[game-loop] tombol: " + key);
            if (key == 'x') {
                game.requestExit();
            }
        }
    }
}
