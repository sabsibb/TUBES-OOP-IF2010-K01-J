@FunctionalInterface
public interface TileCreator {
    // cara membuat satu jenis tile dari posisinya
    Tile create(Position p);
}