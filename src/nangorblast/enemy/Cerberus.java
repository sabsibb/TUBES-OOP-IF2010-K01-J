package nangorblast.enemy;

import java.util.List;

import nangorblast.core.Position;
import nangorblast.engine.Game;

// boss pertama black fortress, alur serangannya udah diatur di Boss
public class Cerberus extends Boss {

    public static final int MAX_HEALTH = 4;

    // object polanya dipake terus biar cek "ga boleh sama 2x berturut" di Boss jalan
    private final List<AttackPattern> patterns;

    public Cerberus(Position start, Game game) {
        super(start, MAX_HEALTH, game);
        this.patterns = List.of(new MissileBarrage(game.getRandom()), new LaserSweep(game.getRandom()));
    }

    @Override
    protected List<AttackPattern> patternsForPhase(int phase) {
        // fase 2 polanya sama, areanya aja yang gede
        return patterns;
    }
}
