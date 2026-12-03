package nangorblast.engine;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.Objects;

/** Satu catatan di papan skor. Disimpan per baris dengan format skor;jumlahPemain;tanggal. */
public record ScoreEntry(int score, int playerCount, LocalDate date) {

    /** Skor besar duluan. Kalau seri, yang lebih dulu mencetak skor menang. */
    public static final Comparator<ScoreEntry> BEST_FIRST =
            Comparator.comparingInt(ScoreEntry::score).reversed().thenComparing(ScoreEntry::date);

    private static final String SEPARATOR = ";";

    public ScoreEntry {
        if (score < 0) {
            throw new IllegalArgumentException("skor tidak boleh negatif: " + score);
        }
        if (playerCount < 1 || playerCount > Game.MAX_PLAYERS) {
            throw new IllegalArgumentException("jumlah pemain tidak valid: " + playerCount);
        }
        Objects.requireNonNull(date, "date");
    }

    String toLine() {
        return score + SEPARATOR + playerCount + SEPARATOR + date;
    }

    static ScoreEntry fromLine(String line) {
        String[] parts = line.trim().split(SEPARATOR);
        if (parts.length != 3) {
            throw new IllegalArgumentException("butuh 3 kolom, dapat " + parts.length);
        }
        try {
            return new ScoreEntry(
                    Integer.parseInt(parts[0].trim()),
                    Integer.parseInt(parts[1].trim()),
                    LocalDate.parse(parts[2].trim()));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("tanggal tidak valid: " + parts[2], e);
        }
    }
}
