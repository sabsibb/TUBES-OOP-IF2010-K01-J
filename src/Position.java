/** Koordinat satu tile di grid. */
public record Position(int row, int col) {

    /** Posisi satu langkah ke arah d. */
    public Position step(Direction d) {
        return new Position(row + d.dRow(), col + d.dCol());
    }
}
