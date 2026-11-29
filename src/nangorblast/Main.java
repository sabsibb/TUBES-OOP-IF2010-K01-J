package nangorblast;

import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import javax.swing.WindowConstants;

import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;
import com.googlecode.lanterna.terminal.swing.SwingTerminalFrame;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import nangorblast.engine.Game;
import nangorblast.engine.GameLoop;
import nangorblast.engine.HighScoreBoard;
import nangorblast.engine.KeyMap;
import nangorblast.engine.input.GuiInputHandler;
import nangorblast.engine.input.InputHandler;
import nangorblast.engine.input.InputSource;
import nangorblast.ui.GuiRenderer;
import nangorblast.ui.MenuScreen;
import nangorblast.ui.Renderer;
import nangorblast.ui.TerminalRenderer;

/**
 * Titik mulai. Menyusun MVC-nya:
 * model = Game dan isinya, view = Renderer, controller = InputSource + KeyMap + Command + GameLoop.
 */
public final class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);
    private static final int QUEUE_CAPACITY = 64;
    private static final Path HIGH_SCORE_FILE = Path.of("config", "highscores.txt");

    private enum Mode { TERMINAL, GUI }

    private Main() {
    }

    public static void main(String[] args) {
        Mode mode;
        try {
            mode = parseMode(args);
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            System.err.println("Pemakaian: make run   atau   make run-gui");
            System.exit(2);
            return;
        }

        Thread.setDefaultUncaughtExceptionHandler(
                (t, e) -> log.error("thread {} berhenti karena error", t.getName(), e));

        HighScoreBoard board = new HighScoreBoard(HIGH_SCORE_FILE);
        board.load();
        Game game = new Game(board);
        MenuScreen menu = new MenuScreen();
        KeyMap keyMap = new KeyMap(menu);
        BlockingQueue<Character> queue = new ArrayBlockingQueue<>(QUEUE_CAPACITY);

        log.info("Nangor Blast mulai, mode {}", mode);
        try {
            if (mode == Mode.GUI) {
                GuiRenderer renderer = new GuiRenderer(menu);
                run(game, renderer, new GuiInputHandler(renderer.getComponent(), queue), keyMap, queue);
                // thread Swing tidak berhenti sendiri
                System.exit(0);
            } else {
                runTerminal(game, menu, keyMap, queue);
            }
        } catch (IOException e) {
            log.error("terminal tidak bisa dibuka", e);
            System.err.println("Gagal membuka terminal: " + e.getMessage());
            System.exit(1);
        }
    }

    private static Mode parseMode(String[] args) {
        if (args.length == 0) {
            return Mode.TERMINAL;
        }
        if (args.length > 1) {
            throw new IllegalArgumentException("Terlalu banyak argumen.");
        }
        return switch (args[0]) {
            case "--terminal" -> Mode.TERMINAL;
            case "--gui" -> Mode.GUI;
            default -> throw new IllegalArgumentException("Argumen tidak dikenal: " + args[0]);
        };
    }

    private static void runTerminal(Game game, MenuScreen menu, KeyMap keyMap,
                                    BlockingQueue<Character> queue) throws IOException {
        DefaultTerminalFactory factory = new DefaultTerminalFactory().setTerminalEmulatorTitle("Nangor Blast");
        // Lanterna 3.1 belum bisa memakai console Windows, jadi di Windows dibuka jendela terminal sendiri
        if (System.getProperty("os.name", "").toLowerCase().startsWith("windows")) {
            factory.setPreferTerminalEmulator(true);
        }
        Terminal terminal = factory.createTerminal();
        if (terminal instanceof SwingTerminalFrame frame) {
            // tombol X di jendela -> shutdown hook menghentikan game dengan rapi
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        }

        Screen screen = new TerminalScreen(terminal);
        screen.startScreen();
        screen.setCursorPosition(null);
        try {
            run(game, new TerminalRenderer(screen, menu), new InputHandler(screen, queue), keyMap, queue);
        } finally {
            // apa pun yang terjadi, terminal harus dikembalikan normal
            screen.stopScreen();
        }
    }

    private static void run(Game game, Renderer renderer, InputSource input,
                            KeyMap keyMap, BlockingQueue<Character> queue) {
        GameLoop loop = new GameLoop(game, renderer, keyMap, queue);
        Thread loopThread = new Thread(loop, "game-loop");
        Thread mainThread = Thread.currentThread();

        // Ctrl+C: hentikan loop, lalu tunggu main merapikan terminal
        Thread hook = new Thread(() -> {
            loop.stop();
            input.stop();
            try {
                mainThread.join(1000);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }, "shutdown");
        Runtime.getRuntime().addShutdownHook(hook);

        input.start();
        loopThread.start();
        try {
            loopThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            loop.stop();
        } finally {
            input.stop();
            renderer.close();
            try {
                Runtime.getRuntime().removeShutdownHook(hook);
            } catch (IllegalStateException alreadyShuttingDown) {
                // JVM sedang mati karena Ctrl+C, hook tetap jalan
            }
        }
        log.info("program selesai");
    }
}
