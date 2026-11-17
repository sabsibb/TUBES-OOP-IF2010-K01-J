/** Satu aksi dari tombol. Dibuat oleh KeyMap, dijalankan GameLoop lewat method di Game. */
public interface Command {
    void execute(Game game);
}
