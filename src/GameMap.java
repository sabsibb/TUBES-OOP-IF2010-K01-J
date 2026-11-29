import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;

// peta 14 x 10, map E
public class GameMap implements Updatable {
    public static final int ROWS = 10;
    public static final int COLS = 14;

    private final Grid<Tile> tiles = new Grid<>(ROWS, COLS);
    private final Grid<Block> blocks = new Grid<>(ROWS, COLS);
    private Position playerSpawn;
    private Position bossSpawn;
    private Position exit;
    private final List<Position> enemySpawns = new ArrayList<>();
    private Consumer<Position> blockDestroyedListener = p -> { };

    public GameMap() {
    }

    // nantinya akan dipakai oleh MapLoader
    public void setTile(Position p, Tile t) {
        tiles.set(p, t);
    }

    public void setBlock(Position p, Block b) {
        blocks.set(p, b);
    }

    public void setPlayerSpawn(Position p) {
        playerSpawn = p;
    }

    public void addEnemySpawn(Position p) {
        enemySpawns.add(p);
    }

    public void setBossSpawn(Position p) {
        bossSpawn = p;
    }

    public void setExit(Position p) {
        exit = p;
    }

    // jevon tolong pasang yang PowerUpSpawner::onBlockDestroyed disini yes
    public void setBlockDestroyedListener(Consumer<Position> l) {
        blockDestroyedListener = (l != null) ? l : p -> { };
    }

    public Tile getTile(Position p) {
        return tiles.get(p);
    }

    public Block getBlock(Position p) {
        return blocks.get(p);
    }

    public Position getPlayerSpawn() {
        return playerSpawn;
    }

    public List<Position> getEnemySpawns() {
        return Collections.unmodifiableList(enemySpawns);
    }

    public Position getBossSpawn() {
        return bossSpawn;
    }

    public Position getExit() {
        return exit;
    }

    public boolean inBounds(Position p) {
        return tiles.inBounds(p);
    }

    // masuk ke aturan dalam peta
    // bisa dilalui ketika pemain di dalam peta, tidak ada block aktif, dan tilenya walkable
    public boolean isWalkable(Position p) {
        if (!inBounds(p)) {
            return false;
        }
        Block b = blocks.get(p);
        if (b != null && b.isActive()) {
            return false;
        }
        Tile t = tiles.get(p);
        return t != null && t.isWalkable();
    }

    // ledakan berhenti ketika di luar peta, ada block aktif, atau tile menghalangi (misalnya Gatenya dalam kondisi closed)
    public boolean blocksExplosion(Position p) {
        if (!inBounds(p)) {
            return true;
        }
        Block b = blocks.get(p);
        if (b != null && b.isActive()) {
            return true;
        }
        Tile t = tiles.get(p);
        return t == null || t.blocksExplosion();
    }

    // nantinya akan dipanggil Explosion, bernilai true kalau block di p hancur
    public boolean hitBlock(Position p, BombType type) {
        Block b = blocks.get(p);
        if (b == null || !b.isActive()) {
            return false;
        }
        boolean destroyed = b.onHit(type);
        if (destroyed) {
            blocks.set(p, null);
            blockDestroyedListener.accept(p);
        }
        return destroyed;
    }

    public boolean isExit(Position p) {
        return p.equals(exit);
    }

    // tile walkable terdekat dari p yang tidak ditempati
    public Optional<Position> findNearestFree(Position p, Predicate<Position> occupied) {
        return tiles.findNearest(p, this::isWalkable,
                q -> isWalkable(q) && !occupied.test(q));
    }

    @Override
    public void update(double dt) {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                Tile t = tiles.get(new Position(r, c));
                if (t != null) {
                    t.update(dt);
                }
            }
        }
    }
}