package nangorblast.player;

public enum ScoreSource {
    NORMAL_ENEMY(100),
    BOSS(500),
    TWIN_BOSS(250);

    private final int points;

    ScoreSource(int points) {
        this.points = points;
    }

    public int points() {
        return points;
    }
}
