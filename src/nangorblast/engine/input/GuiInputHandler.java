package nangorblast.engine.input;

import java.awt.Component;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Objects;
import java.util.concurrent.BlockingQueue;

import javax.swing.SwingUtilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import nangorblast.engine.KeyMap;

/**
 * Versi GUI dari InputHandler (bonus B01). Listener ini jalan di thread Swing (EDT),
 * dan sama seperti versi terminal, kerjanya cuma mengisi antrean.
 */
public final class GuiInputHandler extends KeyAdapter implements InputSource {

    private static final Logger log = LoggerFactory.getLogger(GuiInputHandler.class);

    private final Component component;
    private final BlockingQueue<Character> inputQueue;

    public GuiInputHandler(Component component, BlockingQueue<Character> inputQueue) {
        this.component = Objects.requireNonNull(component, "component");
        this.inputQueue = Objects.requireNonNull(inputQueue, "inputQueue");
    }

    @Override
    public void start() {
        SwingUtilities.invokeLater(() -> {
            component.addKeyListener(this);
            component.setFocusable(true);
            component.requestFocusInWindow();
            log.info("input GUI aktif");
        });
    }

    @Override
    public void stop() {
        SwingUtilities.invokeLater(() -> component.removeKeyListener(this));
    }

    @Override
    public void keyTyped(KeyEvent e) {
        char c = e.getKeyChar();
        // ESC, Enter, Backspace diambil dari keyPressed supaya tidak dobel
        if (c == KeyEvent.CHAR_UNDEFINED || Character.isISOControl(c)) {
            return;
        }
        offer(c);
    }

    // panah dan ESC tidak memicu keyTyped, jadi ditangkap di sini
    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP -> offer(KeyMap.ARROW_UP);
            case KeyEvent.VK_DOWN -> offer(KeyMap.ARROW_DOWN);
            case KeyEvent.VK_LEFT -> offer(KeyMap.ARROW_LEFT);
            case KeyEvent.VK_RIGHT -> offer(KeyMap.ARROW_RIGHT);
            case KeyEvent.VK_ESCAPE -> offer(KeyMap.ESC);
            case KeyEvent.VK_ENTER -> offer(KeyMap.ENTER);
            case KeyEvent.VK_BACK_SPACE -> offer(KeyMap.BACKSPACE);
            default -> { }
        }
    }

    private void offer(char key) {
        if (!inputQueue.offer(key)) {
            log.debug("antrean penuh, tombol {} dibuang", (int) key);
        }
    }
}
