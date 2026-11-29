// block yang memiliki simbOL D ( D ) akan hancur apabila terkenal ledakan, setelah itu tilenya dapat dilalui
public class DestructibleBlock extends Block {
    public DestructibleBlock(Position position) {
        super(position);
    }

    @Override
    public boolean onHit(BombType type) {
        if (!isActive()) {
            return false;
        }
        deactivate();
        return true;
    }

    @Override
    public char symbol() {
        return 'D';
    }
}