package nangorblast.engine;

import nangorblast.core.Resettable;
import nangorblast.core.Updatable;

/** Hitung mundur 300 detik. Hanya maju saat Game memanggil update, jadi otomatis berhenti saat pause. */
public final class GameTimer implements Updatable, Resettable {

    private static final double DURATION_SECONDS = 300.0;

    private double remaining = DURATION_SECONDS;

    @Override
    public void update(double dt) {
        if (Double.isNaN(dt) || dt < 0) {
            throw new IllegalArgumentException("dt tidak valid: " + dt);
        }
        remaining = Math.max(0.0, remaining - dt);
    }

    public boolean isExpired() {
        return remaining <= 0.0;
    }

    // dibulatkan ke atas: sisa 0.4 detik tetap tampil 1, bukan 0
    public int getRemainingSeconds() {
        return (int) Math.ceil(remaining);
    }

    @Override
    public void reset() {
        remaining = DURATION_SECONDS;
    }
}
