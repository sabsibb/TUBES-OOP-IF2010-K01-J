import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class Main {
    private Main() {
    }

    public static void main(String[] args) throws InterruptedException {
        BlockingQueue<Character> inputQueue = new LinkedBlockingQueue<>();
        Game game = new Game();
        game.startForTesting();

        InputHandler input = new InputHandler(inputQueue);
        GameLoop loop = new GameLoop(game, inputQueue);

        Thread loopThread = new Thread(loop, "game-loop");
        input.start();
        loopThread.start();
        System.out.println("Nangor Blast (kerangka M1). Ketik huruf lalu Enter, 'x' untuk keluar.");

        loopThread.join();
        input.stop();
    }
}
