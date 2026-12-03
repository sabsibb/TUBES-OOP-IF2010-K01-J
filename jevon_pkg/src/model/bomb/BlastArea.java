package model.bomb;
import java.util.Set;
import model.Position;

// Menyimpan tile yang terkena ledakan dan block yang berhasil dihancurkan.
public record BlastArea(Set<Position> tiles, Set<Position> destroyedBlocks){

}