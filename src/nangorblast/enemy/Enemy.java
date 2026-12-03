package nangorblast.enemy;

import java.util.HashSet;
import java.util.Set;
import nangorblast.core.Entity;
import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.player.Player;
import nangorblast.player.ScoreSource;

public abstract class Enemy extends Entity {

    protected int health;
    protected final double speed;               
    protected final ScoreSource scoreSource;
    protected double moveTimer = 0.0;
    protected final Game game;
    private final Set<Player> touching = new HashSet<>();   

    protected Enemy(Position start, int health, double speed, ScoreSource scoreSource, Game game) {
        super(start);
        this.health = health;
        this.speed = speed;
        this.scoreSource = scoreSource;
        this.game = game;
    }

    public int getHealth() {
        return health;
    }

    public double getSpeed() {
        return speed;
    }

    public int getScoreValue() {
        return scoreSource.points();
    }

    public void takeDamage(int amount) {
        if (!isActive() || amount <= 0) {
            return;
        }
        health = Math.max(0, health - amount);
        if (health == 0) {
            setActive(false);
            onDefeated();
        }
    }

    /** Dipanggil sekali saat health menjadi 0. */
    protected void onDefeated() {
        game.getScore().award(scoreSource);
    }

    protected boolean canMoveTo(Position p) {
        if (!game.getCurrentMap().isWalkable(p)) {
            return false;
        }
        if (game.getEnemyManager().hasEnemyAt(p)) {
            return false;
        }
        return !game.getBombSystem().hasBombAt(p);
    }

    protected boolean tryMoveTo(Position p) {
        if (!canMoveTo(p)) {
            return false;
        }
        setPosition(p);
        checkContact();
        return true;
    }

    protected void checkContact() {
        for (Player p : game.getPlayers()) {
            boolean overlapping = p.isAlive() && p.getPosition().equals(getPosition());
            if (!overlapping) {
                touching.remove(p);
                continue;
            }
            if (!touching.contains(p) && p.takeDamage(new Object())) {   // tanda baru tiap kontak
                touching.add(p);
            }
        }
    }

    protected boolean readyToMove(double dt) {
        if (speed <= 0) {
            return false;
        }
        moveTimer += dt;
        double interval = 1.0 / speed;
        if (moveTimer >= interval) {
            moveTimer -= interval;
            return true;
        }
        return false;
    }

    protected Player findNearestPlayer() {
        Player best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (Player p : game.getPlayers()) {
            if (!p.isAlive()) {
                continue;
            }
            int d = distance(getPosition(), p.getPosition());
            if (d < bestDistance) {
                bestDistance = d;
                best = p;
            }
        }
        return best;
    }

    protected static int distance(Position a, Position b) {
        return Math.abs(a.row() - b.row()) + Math.abs(a.col() - b.col());
    }
}
