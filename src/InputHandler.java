import java.io.IOException;
import java.util.concurrent.BlockingQueue;

// thread input: baca tombol lalu masukkan ke antrean
// sementara pakai System.in, nanti diganti library terminal
public class InputHandler implements InputSource, Runnable {
    private final BlockingQueue<Character> inputQueue;
    private Thread thread;
    private volatile boolean running = false;

    public InputHandler(BlockingQueue<Character> inputQueue) {
        this.inputQueue = inputQueue;
    }

    @Override
    public void start() {
        running = true;
        thread = new Thread(this, "input");
        thread.setDaemon(true);
        thread.start();
    }

    @Override
    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        try {
            while (running) {
                int c = System.in.read();
                if (c == -1) {
                    break;
                }
                if (Character.isWhitespace(c)) {
                    continue;
                }
                inputQueue.offer(Character.toLowerCase((char) c));
            }
        } catch (IOException e) {
            System.err.println("[input] gagal membaca tombol: " + e.getMessage());
        }
    }
}
