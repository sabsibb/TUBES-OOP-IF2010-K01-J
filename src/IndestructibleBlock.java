public class IndestructibleBlock extends Block {
    // block yang memiliki simbol pagar ( # ) tidak bisa dihancurkan, menahan gerak dan ledakan 
    public IndestructibleBlock(Position position) {
        super(position);
    }

    @Override
    public boolean onHit(BombType type) { // ini masih nunggu @jevon juga
        return false;
    }

    @Override
    public char symbol() {
        return '#';
    }
}