package nangorblast.player;

import java.util.Objects;

// skor bareng buat semua pemain, dibikin baru tiap restart
public final class Score {

    public static final int POINTS_PER_LIFE = 100;
    public static final int POINTS_PER_SECOND = 10;

    private int value;
    private boolean winBonusGiven;

    public void award(ScoreSource source) {
        Objects.requireNonNull(source, "source");
        value += source.points();
    }

    // cuma dipanggil pas WIN, dan cuma sekali
    public void addWinBonus(int remainingSeconds, int remainingLives) {
        if (remainingSeconds < 0 || remainingLives < 0) {
            throw new IllegalArgumentException("sisa waktu dan nyawa tidak boleh negatif");
        }
        if (winBonusGiven) {
            return;
        }
        winBonusGiven = true;
        value += remainingLives * POINTS_PER_LIFE + remainingSeconds * POINTS_PER_SECOND;
    }

    public int getValue() {
        return value;
    }
}
