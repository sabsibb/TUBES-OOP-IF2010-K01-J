package nangorblast.enemy;

import java.util.ArrayList;
import java.util.List;
import nangorblast.engine.Game;
import nangorblast.core.Position;
import nangorblast.core.Updatable;
import nangorblast.player.Player;


public class SecuritySystem implements Updatable {

    private static final double DURATION = 6.0;
    private static final double WARNING_AT = 5.0;

    private final Game game;
    private final List<SwitchTile> switches = new ArrayList<>();
    private final List<GateTile> gates = new ArrayList<>();
    private final List<LaserTrapTile> laserTraps = new ArrayList<>();

    private double elapsed = 0.0;
    private boolean running = false;
    private boolean warning = false;
    private int nextActivationId = 1;

    public SecuritySystem(Game game) {
        this.game = game;
    }

    public void registerSwitch(SwitchTile s) {
        switches.add(s);
        s.setSecuritySystem(this);
    }

    public void registerGate(GateTile g) {
        gates.add(g);
    }

    public void registerLaserTrap(LaserTrapTile l) {
        laserTraps.add(l);
    }

    @Override
    public void update(double dt) {
        if (running) {
            elapsed += dt;
            if (elapsed >= DURATION) {
                finishCycle();
            } else if (elapsed >= WARNING_AT && !warning) {
                startWarning();
            }
        }
        retryClosingGates();
        damagePlayersOnLasers();
    }

    public void activate() {
        elapsed = 0.0;
        running = true;
        warning = false;
        openGates();
        for (LaserTrapTile l : laserTraps) {
            l.deactivate();
        }
    }

    public boolean isRunning() {
        return running;
    }

    public boolean isWarning() {
        return warning;
    }

    public List<Position> getWarningTiles() {
        List<Position> result = new ArrayList<>();
        for (LaserTrapTile l : laserTraps) {
            if (l.isWarning()) {
                result.add(l.getPosition());
            }
        }
        return result;
    }

    private void openGates() {
        for (GateTile g : gates) {
            g.open();
        }
    }

    private void startWarning() {
        warning = true;
        for (LaserTrapTile l : laserTraps) {
            l.startWarning();
        }
    }

    private void finishCycle() {
        running = false;
        warning = false;
        reactivateLasers();
        closeGates();
    }

    private void reactivateLasers() {
        int id = nextActivationId++;
        for (LaserTrapTile l : laserTraps) {
            l.activate(id);
        }
    }

    private void closeGates() {
        for (GateTile g : gates) {
            g.requestClose();
        }
    }

    private void retryClosingGates() {
        for (GateTile g : gates) {
            g.tryClose(game::isOccupied);
        }
    }

    private void damagePlayersOnLasers() {
        for (Player p : game.getPlayers()) {
            if (!p.isAlive()) {
                continue;
            }
            for (LaserTrapTile l : laserTraps) {
                if (l.isActive() && l.getPosition().equals(p.getPosition())) {
                    l.tryDamage(p);
                }
            }
        }
    }
}