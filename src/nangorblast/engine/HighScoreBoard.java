package nangorblast.engine;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Papan 10 skor tertinggi (bonus kreativitas). Disimpan sebagai teks di folder config.
 * File yang hilang atau rusak tidak bikin game crash: baris jelek dilewati, sisanya tetap dipakai.
 */
public final class HighScoreBoard {

    private static final Logger log = LoggerFactory.getLogger(HighScoreBoard.class);
    private static final int MAX_ENTRIES = 10;
    private static final String HEADER = "# skor;jumlahPemain;tanggal";

    private final List<ScoreEntry> entries = new ArrayList<>();
    private final Path file;

    public HighScoreBoard(Path file) {
        this.file = Objects.requireNonNull(file, "file");
    }

    public void load() {
        entries.clear();
        if (Files.notExists(file)) {
            log.info("{} belum ada, papan skor mulai kosong", file);
            return;
        }

        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.warn("gagal membaca {}, papan skor mulai kosong", file, e);
            return;
        }

        int lineNo = 0;
        for (String line : lines) {
            lineNo++;
            if (line.isBlank() || line.startsWith("#")) {
                continue;
            }
            try {
                entries.add(ScoreEntry.fromLine(line));
            } catch (IllegalArgumentException e) {
                log.warn("{} baris {} dilewati: {}", file, lineNo, e.getMessage());
            }
        }
        entries.sort(ScoreEntry.BEST_FIRST);
        trim();
        log.info("{} skor dimuat dari {}", entries.size(), file);
    }

    /** @return true kalau skor ini masuk 10 besar */
    public boolean submit(ScoreEntry entry) {
        Objects.requireNonNull(entry, "entry");
        entries.add(entry);
        entries.sort(ScoreEntry.BEST_FIRST);
        boolean masuk = entries.indexOf(entry) < MAX_ENTRIES;
        trim();
        if (masuk) {
            save();
        }
        return masuk;
    }

    public List<ScoreEntry> getEntries() {
        return List.copyOf(entries);
    }

    private void trim() {
        while (entries.size() > MAX_ENTRIES) {
            entries.remove(entries.size() - 1);
        }
    }

    // tulis ke file sementara dulu, baru dipindah, supaya file lama tidak rusak kalau program mati di tengah
    private void save() {
        List<String> lines = new ArrayList<>(entries.size() + 1);
        lines.add(HEADER);
        for (ScoreEntry e : entries) {
            lines.add(e.toLine());
        }

        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.write(tmp, lines, StandardCharsets.UTF_8);
            try {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
            log.debug("papan skor disimpan ke {}", file);
        } catch (IOException e) {
            log.error("papan skor gagal disimpan ke {}", file, e);
        }
    }
}
