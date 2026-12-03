package nangorblast.enemy;

/**
 * B05 - State pattern untuk siklus serang boss:
 * COOLDOWN -> WARNING -> ATTACKING -> COOLDOWN.
 * Boss hanya bergantung pada interface ini (Dependency Inversion).
 */
public interface BossCycleState {

    /** Nilai enum untuk dibaca Renderer lewat Boss.getState(). */
    BossState id();

    /** Dipanggil sekali saat state ini menjadi aktif. */
    void enter(Boss boss);

    void update(Boss boss, double dt);
}
