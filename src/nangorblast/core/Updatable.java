package nangorblast.core;

public interface Updatable {

    /** Maju selama dt detik. Hanya dipanggil dari thread game-loop. */
    void update(double dt);
}
