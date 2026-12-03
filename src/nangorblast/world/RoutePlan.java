package nangorblast.world;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import nangorblast.core.Position;

// hasil analisis rute untuk satu kecepatan player
// path berisi petak yang dilewati dari spawn ke boss lalu ke pintu keluar
public record RoutePlan(double speed, boolean feasible, FailReason reason,
                        int livesLost, double seconds, Set<String> tricks,
                        List<Position> path, int bombs, int switchPresses) {

    // peta yang gagal tidak punya rute
    public static RoutePlan failed(double speed, FailReason reason) {
        return new RoutePlan(speed, false, reason, 0, 0, Set.of(), List.of(), 0, 0);
    }

    // jumlah langkah termasuk waktu menunggu bom
    public int steps() {
        return (int) Math.round(seconds * speed);
    }

    public String summary() {
        String how = tricks.isEmpty() ? "jalan biasa" : String.join(" + ", tricks);
        if (!feasible) {
            return String.format(Locale.ROOT, "speed %.1f: TIDAK BISA (%s)", speed, reason.text());
        }
        return String.format(Locale.ROOT, "speed %.1f: BISA, %.1f detik, -%d nyawa, via %s",
                speed, seconds, livesLost, how);
    }
}
