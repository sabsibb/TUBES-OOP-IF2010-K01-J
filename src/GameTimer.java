/** Timer permainan: hitung mundur, berhenti saat game di-pause (karena update() hanya dipanggil saat PLAYING). */
public class GameTimer implements Updatable, Resettable {
    // F00.2 butir 6: timer dimulai dari 300 detik
    private static final double DURATION_SECONDS = 300;

    private double remaining = DURATION_SECONDS;

    @Override
    public void update(double dt) {
        remaining = Math.max(0, remaining - dt);
    }

    public boolean isExpired() {
        return remaining <= 0;
    }

    public int getRemainingSeconds() {
        return (int) Math.ceil(remaining);
    }

    @Override
    public void reset() {
        remaining = DURATION_SECONDS;
    }
}
