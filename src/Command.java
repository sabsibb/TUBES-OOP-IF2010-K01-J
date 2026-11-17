/** Satu aksi dari tombol. Dipilih KeyMap, dijalankan GameLoop. */
public interface Command {
    void execute(Game game);
}
