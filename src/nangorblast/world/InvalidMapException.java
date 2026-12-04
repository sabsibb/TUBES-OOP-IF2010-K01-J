package nangorblast.world;

public class InvalidMapException extends Exception {
    // exception ketika peta tidak valid, akan dicatch dan tetap di MENU
    private static final long serialVersionUID = 1L;

    public InvalidMapException(String message) {
        super(message);
    }

    public InvalidMapException(String message, Throwable cause) {
        super(message, cause);
    }
}