package nangorblast.engine;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import nangorblast.core.GameState;
import nangorblast.engine.command.Command;
import nangorblast.ui.Renderer;

/**
 * Thread "game-loop". Tiap tick (50 ms): ambil tombol, jalankan Command, update game, gambar.
 * Ini satu-satunya thread yang boleh mengubah isi Game.
 */
public final class GameLoop implements Runnable {

    private static final Logger log = LoggerFactory.getLogger(GameLoop.class);
    private static final long TICK_MILLIS = 50;
    // kalau komputer sempat macet, dt dibatasi supaya bom/enemy tidak "lompat" jauh
    private static final double MAX_DT = 0.25;
    // tombol yang ditahan bisa membanjiri antrean, sisanya diproses tick berikutnya
    private static final int MAX_KEYS_PER_TICK = 16;

    private final Game game;
    private final Renderer renderer;
    private final KeyMap keyMap;
    private final BlockingQueue<Character> inputQueue;
    private volatile boolean running = true;

    public GameLoop(Game game, Renderer renderer, KeyMap keyMap, BlockingQueue<Character> inputQueue) {
        this.game = Objects.requireNonNull(game, "game");
        this.renderer = Objects.requireNonNull(renderer, "renderer");
        this.keyMap = Objects.requireNonNull(keyMap, "keyMap");
        this.inputQueue = Objects.requireNonNull(inputQueue, "inputQueue");
    }

    @Override
    public void run() {
        log.info("game loop jalan, tick {} ms", TICK_MILLIS);
        long last = System.nanoTime();

        while (running) {
            long start = System.nanoTime();
            double dt = Math.min((start - last) / 1e9, MAX_DT);
            last = start;

            processInput();
            game.update(dt);
            renderer.render(game);

            if (game.isExitRequested()) {
                break;
            }
            sleepUntilNextTick(start);
        }
        running = false;
        log.info("game loop berhenti");
    }

    public void stop() {
        running = false;
    }

    private void processInput() {
        for (int i = 0; i < MAX_KEYS_PER_TICK; i++) {
            Character key = inputQueue.poll();
            if (key == null) {
                return;
            }
            // state dibaca ulang tiap tombol, karena tombol sebelumnya bisa saja mengubahnya
            GameState state = game.getGameState();
            Optional<Command> command = keyMap.commandFor(key, state);
            if (command.isEmpty()) {
                log.debug("tombol {} tidak dipakai di state {}", (int) key, state);
                continue;
            }
            try {
                command.get().execute(game);
            } catch (RuntimeException e) {
                // satu command error tidak boleh menghentikan seluruh game
                log.error("{} gagal di state {}", command.get(), state, e);
            }
        }
    }

    private void sleepUntilNextTick(long tickStart) {
        long elapsed = System.nanoTime() - tickStart;
        long sisa = TimeUnit.MILLISECONDS.toNanos(TICK_MILLIS) - elapsed;
        if (sisa <= 0) {
            log.debug("tick telat {} ms", TimeUnit.NANOSECONDS.toMillis(-sisa));
            return;
        }
        try {
            TimeUnit.NANOSECONDS.sleep(sisa);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            running = false;
        }
    }
}
