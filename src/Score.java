package manager;
import model.Resettable;
import model.enums.ScoreSource;

/** Mengatur perhitungan skor pemain selama permainan. */
public final class Score implements Resettable {
    private int value;
    private boolean endBonusGiven;

    public void award(ScoreSource src) {
        if (src != null) value += src.points();
    }

    /** Menambahkan bonus dari sisa nyawa dan waktu ketika pemain menang. */
    public void awardEndBonus(int livesLeft, int secondsLeft) {
        if (endBonusGiven) return;
        value += Math.max(0, livesLeft) * ScoreSource.LIFE_LEFT.points()
               + Math.max(0, secondsLeft) * ScoreSource.SECOND_LEFT.points();
        endBonusGiven = true;
    }
    public int getValue() { return value; }
    @Override public void reset() { value = 0; endBonusGiven = false; }
}