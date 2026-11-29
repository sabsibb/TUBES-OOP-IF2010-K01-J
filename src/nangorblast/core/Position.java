package nangorblast.core;

import java.util.Objects;

/** Koordinat satu petak. Baris dan kolom mulai dari 1. */
public record Position(int row, int col) {

    public Position step(Direction d) {
        Objects.requireNonNull(d, "direction");
        return new Position(row + d.dRow(), col + d.dCol());
    }

    @Override
    public String toString() {
        return "(" + row + "," + col + ")";
    }
}
