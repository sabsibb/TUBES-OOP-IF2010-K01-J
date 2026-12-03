package nangorblast.enemy;

import java.util.List;
import nangorblast.core.Position;
import nangorblast.engine.Game;

public class Altair extends Boss {

    private static final int MAX_HEALTH = 4;

    private final VegaBeamPattern vegaBeam;
    private final XBeamPattern xBeam;

    public Altair(Position start, Game game) {
        super(start, MAX_HEALTH, game);
        this.vegaBeam = new VegaBeamPattern(game.getRandom());
        this.xBeam = new XBeamPattern();
    }

    @Override
    protected List<AttackPattern> patternsForPhase(int phase) {
        return phase == 1 ? List.of(vegaBeam, xBeam) : List.of(xBeam);
    }
}
