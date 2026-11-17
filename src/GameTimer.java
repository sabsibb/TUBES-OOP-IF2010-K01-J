// timer mundur
public class GameTimer implements Updatable, Resettable {
    // 300 detik sesuai spek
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
