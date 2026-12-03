package nangorblast.world;

// alasan sebuah peta tidak bisa diselesaikan pada kecepatan tertentu
public enum FailReason {
    NONE("bisa diselesaikan"),
    GATE_TOO_FAR("Gate terlalu jauh dari Switch, jendela 6 detik tidak cukup"),
    TOO_MANY_LIVES("nyawa habis sebelum sampai tujuan"),
    OVER_TIME("melebihi batas 300 detik"),
    TOO_COMPLEX("terlalu banyak Laser di jalur, analisis rute dihentikan");

    private final String text;

    FailReason(String text) {
        this.text = text;
    }

    public String text() {
        return text;
    }
}
