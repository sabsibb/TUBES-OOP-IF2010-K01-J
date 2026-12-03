
package model.enums;

// Menyimpan jumlah poin dari setiap sumber score.
public enum ScoreSource {
    NORMAL_ENEMY(100),
    BOSS(500),
    TWIN_BOSS(250),
    LIFE_LEFT(100),
    SECOND_LEFT(10);

    private final int points;

    ScoreSource(int points) {
        this.points = points;
    }

    public int points() {
        return points;
    }
}
