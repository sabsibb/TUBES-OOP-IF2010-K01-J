package nangorblast.player;

public enum BombType {
    NORMAL('o'),
    PUMPED('O'),
    REMOTE('R');

    private final char symbol;

    BombType(char symbol) {
        this.symbol = symbol;
    }

    // simbolnya beda biar kebedain di layar
    public char symbol() {
        return symbol;
    }
}
