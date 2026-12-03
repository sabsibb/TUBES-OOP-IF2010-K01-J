package nangorblast.engine;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import nangorblast.core.Direction;
import nangorblast.core.GameState;
import nangorblast.core.Position;
import nangorblast.core.Resettable;
import nangorblast.core.Updatable;
import nangorblast.enemy.EnemyManager;
import nangorblast.player.BombSystem;
import nangorblast.player.Player;
import nangorblast.player.PowerUpSpawner;
import nangorblast.player.Score;
import nangorblast.ui.MenuAction;
import nangorblast.world.GameMap;
import nangorblast.world.InvalidMapException;
import nangorblast.world.MapLoader;

/**
 * Pusat game: memegang semua bagian, mengatur urutan update, state, dan cek menang/kalah.
 *
 * Aturan thread: semua method di sini hanya dipanggil dari thread game-loop.
 * Thread lain (input terminal, Swing) cuma boleh mengisi antrean tombol.
 * Karena yang mengubah state cuma satu thread, kelas ini tidak butuh lock.
 */
public final class Game implements Updatable, Resettable {

    public static final int MAX_PLAYERS = 2;

    private static final Logger log = LoggerFactory.getLogger(Game.class);
    private static final String DEFAULT_MAP_PATH = "config/maps/black_fortress.txt";
    private static final String CUSTOM_MAP_PATH = "config/maps/custom.txt";
    private static final Map<GameState, Set<GameState>> TRANSITIONS = buildTransitions();

    private GameMap currentMap;
    private final List<Player> players = new ArrayList<>();
    private EnemyManager enemyManager;
    private BombSystem bombSystem;
    private PowerUpSpawner powerUpSpawner;
    private Score score;
    private final GameTimer timer = new GameTimer();
    private GameState gameState = GameState.MENU;
    private final HighScoreBoard highScoreBoard;
    private final Random random;
    private int playerCount = 1;
    private String mapPath = DEFAULT_MAP_PATH;
    private String errorMessage;
    private boolean newHighScore;
    private volatile boolean exitRequested;

    public Game(HighScoreBoard highScoreBoard) {
        this(highScoreBoard, new Random());
    }

    /** Random dari luar supaya hasil acak bisa diulang saat testing (pakai seed). */
    public Game(HighScoreBoard highScoreBoard, Random random) {
        this.highScoreBoard = Objects.requireNonNull(highScoreBoard, "highScoreBoard");
        this.random = Objects.requireNonNull(random, "random");
    }

    // ---------------------------------------------------------------- siklus

    /** Satu siklus Game Process (F09.3). Di luar PLAYING tidak ada yang bergerak, termasuk timer. */
    @Override
    public void update(double dt) {
        if (gameState != GameState.PLAYING) {
            return;
        }
        timer.update(dt);
        for (Player p : players) {
            p.update(dt);
        }
        enemyManager.update(dt);
        bombSystem.update(dt, this);
        powerUpSpawner.update(dt, this);
        currentMap.update(dt);
        placeRespawningPlayers();
        checkEnd();
    }

    /** Restart (F00.4): muat ulang peta yang sama, jadi semua entitas dan mekanisme kembali ke awal. */
    @Override
    public void reset() {
        if (currentMap == null) {
            log.warn("restart diabaikan, belum ada game yang dimulai");
            return;
        }
        startNewGame(playerCount, mapPath);
    }

    public void pause() {
        switch (gameState) {
            case PLAYING -> changeState(GameState.PAUSED);
            case PAUSED -> changeState(GameState.PLAYING);
            default -> log.debug("pause diabaikan di state {}", gameState);
        }
    }

    public void applyMenuAction(MenuAction action) {
        Objects.requireNonNull(action, "action");
        switch (action) {
            case NONE -> { }
            case START_SINGLE -> startNewGame(1, DEFAULT_MAP_PATH);
            case START_COOP -> startNewGame(2, DEFAULT_MAP_PATH);
            case PLAY_CUSTOM_MAP -> startNewGame(1, CUSTOM_MAP_PATH);
            case RESUME -> {
                if (gameState == GameState.PAUSED) {
                    changeState(GameState.PLAYING);
                }
            }
            case RESTART -> reset();
            case BACK_TO_MENU, CLOSE_MAP_MAKER -> changeState(GameState.MENU);
            case OPEN_MAP_MAKER -> changeState(GameState.MAP_MAKER);
            case EXIT -> {
                log.info("pemain memilih Exit");
                exitRequested = true;
            }
            default -> log.warn("aksi menu {} belum ditangani", action);
        }
    }

    // ---------------------------------------------------------------- aksi pemain

    public void movePlayer(int i, Direction d) {
        Objects.requireNonNull(d, "direction");
        activePlayer(i).ifPresent(p -> p.move(d, this));
    }

    public void placeBomb(int i) {
        activePlayer(i).ifPresent(p -> bombSystem.placeBomb(p, this));
    }

    public void selectBomb(int i) {
        activePlayer(i).ifPresent(bombSystem::cycleBombType);
    }

    public void detonate(int i) {
        activePlayer(i).ifPresent(bombSystem::detonate);
    }

    public void kickBomb(int i) {
        activePlayer(i).ifPresent(p -> bombSystem.kick(p, this));
    }

    /** Dipakai Gate (Farrel) dan gerak bomb/player (Jevon). */
    public boolean isOccupied(Position p) {
        Objects.requireNonNull(p, "position");
        if (currentMap == null) {
            return false;
        }
        for (Player pl : players) {
            if (pl.isActive() && pl.getPosition().equals(p)) {
                return true;
            }
        }
        return enemyManager.isOccupied(p) || bombSystem.hasBombAt(p);
    }

    // ---------------------------------------------------------------- internal

    private void startNewGame(int count, String path) {
        if (count < 1 || count > MAX_PLAYERS) {
            throw new IllegalArgumentException("jumlah pemain harus 1.." + MAX_PLAYERS + ", dapat " + count);
        }

        GameMap map;
        try {
            map = MapLoader.load(path);
        } catch (InvalidMapException e) {
            // F00.3: peta tidak valid, tampilkan pesan dan game tidak dimulai
            errorMessage = e.getMessage();
            log.warn("peta {} tidak valid: {}", path, e.getMessage());
            changeState(GameState.MENU);
            return;
        }

        currentMap = map;
        playerCount = count;
        mapPath = path;
        errorMessage = null;
        newHighScore = false;

        players.clear();
        Position spawn = map.getPlayerSpawn();
        players.add(new Player(0, spawn));
        if (count == 2) {
            players.add(new Player(1, map.findNearestWalkable(spawn, Set.of(spawn))));
        }
        bombSystem = new BombSystem();
        powerUpSpawner = new PowerUpSpawner(random);
        powerUpSpawner.prepare(map);
        score = new Score();
        // paling akhir, musuh bisa langsung butuh bomb/skor/pemain
        enemyManager = new EnemyManager(map, this);
        timer.reset();

        changeState(GameState.PLAYING);
        log.info("game dimulai: {} pemain, peta {}", count, path);
    }

    /** F01.2.4: respawn di spawn, kalau lagi ditempati cari tile kosong terdekat. */
    private void placeRespawningPlayers() {
        for (Player p : players) {
            if (!p.isWaitingRespawn()) {
                continue;
            }
            Position spawn = p.getSpawn();
            Position target = spawn;
            if (enemyManager.isOccupied(spawn) || bombSystem.hasBombAt(spawn) || otherPlayerAt(spawn, p)) {
                Set<Position> taken = new HashSet<>();
                for (Player other : players) {
                    if (other != p && other.isAlive()) {
                        taken.add(other.getPosition());
                    }
                }
                bombSystem.getBombs().forEach(b -> taken.add(b.getPosition()));
                enemyManager.getEnemies().stream()
                        .filter(e -> e.isActive())
                        .forEach(e -> taken.add(e.getPosition()));
                taken.add(spawn);
                target = currentMap.findNearestWalkable(spawn, taken);
            }
            p.respawnAt(target);
        }
    }

    private boolean otherPlayerAt(Position pos, Player self) {
        for (Player other : players) {
            if (other != self && other.isAlive() && other.getPosition().equals(pos)) {
                return true;
            }
        }
        return false;
    }

    /** F09.4, dicek di akhir setiap siklus. */
    private void checkEnd() {
        boolean semuaKalah = players.stream().noneMatch(Player::isAlive);
        if (semuaKalah || timer.isExpired()) {
            finish(GameState.LOSE, semuaKalah ? "nyawa habis" : "waktu habis");
            return;
        }

        // mode co-op (B04) cukup semua boss kalah, mode biasa harus semua musuh
        boolean musuhBeres = playerCount == 1 ? enemyManager.allDefeated() : enemyManager.allBossesDefeated();
        boolean adaDiPintu = players.stream()
                .filter(Player::isAlive)
                .anyMatch(p -> currentMap.isExit(p.getPosition()));

        if (musuhBeres && adaDiPintu) {
            finish(GameState.WIN, "sampai pintu keluar");
        }
    }

    private void finish(GameState result, String reason) {
        if (result == GameState.WIN) {
            int sisaNyawa = players.stream().filter(Player::isAlive).mapToInt(Player::getLives).sum();
            score.addWinBonus(timer.getRemainingSeconds(), sisaNyawa);
        }
        changeState(result);

        int akhir = score.getValue();
        newHighScore = akhir > 0 && highScoreBoard.submit(new ScoreEntry(akhir, playerCount, LocalDate.now()));
        log.info("game selesai: {} ({}), skor {}{}", result, reason, akhir, newHighScore ? ", masuk papan skor" : "");
    }

    private Optional<Player> activePlayer(int i) {
        if (gameState != GameState.PLAYING || i < 0 || i >= players.size()) {
            return Optional.empty();
        }
        Player p = players.get(i);
        return p.isAlive() ? Optional.of(p) : Optional.empty();
    }

    private boolean changeState(GameState next) {
        if (next == gameState) {
            return true;
        }
        if (!TRANSITIONS.get(gameState).contains(next)) {
            log.error("perpindahan state {} -> {} tidak diizinkan", gameState, next);
            return false;
        }
        log.info("state {} -> {}", gameState, next);
        gameState = next;
        return true;
    }

    private static Map<GameState, Set<GameState>> buildTransitions() {
        Map<GameState, Set<GameState>> t = new EnumMap<>(GameState.class);
        t.put(GameState.MENU, EnumSet.of(GameState.PLAYING, GameState.MAP_MAKER));
        t.put(GameState.PLAYING, EnumSet.of(GameState.PAUSED, GameState.WIN, GameState.LOSE));
        t.put(GameState.PAUSED, EnumSet.of(GameState.PLAYING, GameState.MENU));
        t.put(GameState.WIN, EnumSet.of(GameState.PLAYING, GameState.MENU));
        t.put(GameState.LOSE, EnumSet.of(GameState.PLAYING, GameState.MENU));
        t.put(GameState.MAP_MAKER, EnumSet.of(GameState.PLAYING, GameState.MENU));
        return Collections.unmodifiableMap(t);
    }

    // ---------------------------------------------------------------- getter

    public GameMap getCurrentMap() {
        return currentMap;
    }

    public List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    public EnemyManager getEnemyManager() {
        return enemyManager;
    }

    public BombSystem getBombSystem() {
        return bombSystem;
    }

    public PowerUpSpawner getPowerUpSpawner() {
        return powerUpSpawner;
    }

    public Score getScore() {
        return score;
    }

    public GameTimer getTimer() {
        return timer;
    }

    public GameState getGameState() {
        return gameState;
    }

    public HighScoreBoard getHighScoreBoard() {
        return highScoreBoard;
    }

    public int getPlayerCount() {
        return playerCount;
    }

    public Random getRandom() {
        return random;
    }

    public Optional<String> getErrorMessage() {
        return Optional.ofNullable(errorMessage);
    }

    public boolean isNewHighScore() {
        return newHighScore;
    }

    public boolean isExitRequested() {
        return exitRequested;
    }
}
