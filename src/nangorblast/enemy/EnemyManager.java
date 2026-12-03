package nangorblast.enemy;

import java.util.ArrayList;
import java.util.List;
import nangorblast.core.Position;
import nangorblast.core.Updatable;
import nangorblast.engine.Game;
import nangorblast.player.Cerberus;   
import nangorblast.world.GameMap;
import nangorblast.world.Tile;

public class EnemyManager implements Updatable {

    private final List<Enemy> enemies = new ArrayList<>();
    private final SecuritySystem securitySystem;
    private final BossSequence bossSequence;

    public EnemyManager(GameMap map, Game game) {
        this.securitySystem = buildSecuritySystem(map, game);
        spawnEnemies(map, game);
        this.bossSequence = new BossSequence(game, map.getBossSpawn(), List.of(
                pos -> new Cerberus(pos, game),
                pos -> new Altair(pos, game)));
    }

    @Override
    public void update(double dt) {
        for (Enemy e : enemies) {
            e.update(dt);
        }
        bossSequence.update(dt);
        securitySystem.update(dt);
    }


    public boolean allDefeated() {
        return allEnemiesDefeated() && allBossesDefeated();
    }

    /** Menang mode co-op (B04): semua boss kalah. */
    public boolean allBossesDefeated() {
        return bossSequence.allDefeated();
    }

    public boolean allEnemiesDefeated() {
        return enemies.stream().noneMatch(Enemy::isActive);
    }

    public boolean isOccupied(Position p) {
        return hasEnemyAt(p);
    }


    public boolean hasEnemyAt(Position p) {
        return getEnemyAt(p) != null;
    }

    public Enemy getEnemyAt(Position p) {
        for (Enemy e : enemies) {
            if (e.isActive() && e.getPosition().equals(p)) {
                return e;
            }
        }
        Boss boss = bossSequence.getCurrentBoss();
        if (boss != null && boss.getPosition().equals(p)) {
            return boss;
        }
        return null;
    }


    /** Musuh biasa yang masih hidup (tidak termasuk boss). */
    public List<Enemy> getEnemies() {
        return enemies.stream().filter(Enemy::isActive).toList();
    }

    public Boss getCurrentBoss() {
        return bossSequence.getCurrentBoss();
    }

    public List<Position> getWarningTiles() {
        List<Position> tiles = new ArrayList<>(securitySystem.getWarningTiles());
        Boss boss = bossSequence.getCurrentBoss();
        if (boss != null) {
            tiles.addAll(boss.getWarningTiles());
        }
        return tiles;
    }

    public List<Position> getAttackTiles() {
        Boss boss = bossSequence.getCurrentBoss();
        return (boss == null) ? List.of() : boss.getAttackTiles();
    }

    private static SecuritySystem buildSecuritySystem(GameMap map, Game game) {
        SecuritySystem system = new SecuritySystem(game);
        for (int r = 1; r <= GameMap.ROWS; r++) {
            for (int c = 1; c <= GameMap.COLS; c++) {
                Tile t = map.getTile(new Position(r, c));
                if (t instanceof SwitchTile s) {
                    system.registerSwitch(s);
                } else if (t instanceof GateTile g) {
                    system.registerGate(g);
                } else if (t instanceof LaserTrapTile l) {
                    system.registerLaserTrap(l);
                }
            }
        }
        return system;
    }

    private void spawnEnemies(GameMap map, Game game) {
        List<Position> spawns = map.getEnemySpawns();
        for (int i = 0; i < spawns.size(); i++) {
            Position spawn = spawns.get(i);
            PatrolRoute route = PatrolRoute.forSpawn(map, spawn);
            if (i % 2 == 0) {
                enemies.add(new ChaseEnemy(spawn, route, game));
            } else {
                enemies.add(new PatrolEnemy(spawn, route, game));
            }
        }
    }
}
