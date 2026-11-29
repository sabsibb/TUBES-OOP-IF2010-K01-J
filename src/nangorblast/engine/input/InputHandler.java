package nangorblast.engine.input;

import java.io.IOException;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.BlockingQueue;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.screen.Screen;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import nangorblast.engine.KeyMap;

/**
 * Thread "input": baca tombol dari terminal, ubah jadi karakter, masukkan ke antrean.
 * Thread ini tidak pernah menyentuh objek game, jadi tidak perlu lock.
 */
public final class InputHandler implements InputSource, Runnable {

    private static final Logger log = LoggerFactory.getLogger(InputHandler.class);
    private static final long POLL_MILLIS = 10;

    private final Screen screen;
    private final BlockingQueue<Character> inputQueue;
    private Thread thread;
    private volatile boolean running;

    public InputHandler(Screen screen, BlockingQueue<Character> inputQueue) {
        this.screen = Objects.requireNonNull(screen, "screen");
        this.inputQueue = Objects.requireNonNull(inputQueue, "inputQueue");
    }

    // synchronized karena start/stop bisa dipanggil dari main dan dari shutdown hook
    @Override
    public synchronized void start() {
        if (running) {
            return;
        }
        running = true;
        thread = new Thread(this, "input");
        thread.setDaemon(true);
        thread.start();
    }

    @Override
    public synchronized void stop() {
        running = false;
        if (thread != null) {
            thread.interrupt();
        }
    }

    @Override
    public void run() {
        log.info("thread input jalan");
        while (running) {
            try {
                KeyStroke stroke = screen.pollInput();
                if (stroke == null) {
                    Thread.sleep(POLL_MILLIS);
                    continue;
                }
                toChar(stroke).ifPresent(this::offer);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (IOException e) {
                log.error("gagal membaca terminal, input dimatikan", e);
                break;
            }
        }
        running = false;
        log.info("thread input berhenti");
    }

    private void offer(char key) {
        if (!inputQueue.offer(key)) {
            log.debug("antrean penuh, tombol {} dibuang", (int) key);
        }
    }

    private Optional<Character> toChar(KeyStroke stroke) {
        return switch (stroke.getKeyType()) {
            case Character -> Optional.ofNullable(stroke.getCharacter());
            case Escape -> Optional.of(KeyMap.ESC);
            case Enter -> Optional.of(KeyMap.ENTER);
            case Backspace -> Optional.of(KeyMap.BACKSPACE);
            case ArrowUp -> Optional.of(KeyMap.ARROW_UP);
            case ArrowDown -> Optional.of(KeyMap.ARROW_DOWN);
            case ArrowLeft -> Optional.of(KeyMap.ARROW_LEFT);
            case ArrowRight -> Optional.of(KeyMap.ARROW_RIGHT);
            case EOF -> {
                log.warn("terminal ditutup (EOF)");
                running = false;
                yield Optional.empty();
            }
            default -> Optional.empty();
        };
    }
}
