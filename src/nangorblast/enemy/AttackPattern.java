package nangorblast.enemy;

import java.util.List;
import nangorblast.core.Position;
import nangorblast.world.GameMap;


public interface AttackPattern {

    String getName();
     * @param map    peta, untuk memeriksa Block yang menghentikan sinar
     * @param origin posisi Boss
     * @param target posisi Player (yang terdekat) saat Warning dimulai
     * @param phase  fase Boss saat ini (1 atau 2)
     */
    void lockTarget(GameMap map, Position origin, Position target, int phase);

    List<Position> getTargetTiles();

    double getActiveDuration();

    boolean triggersVulnerability();
}
