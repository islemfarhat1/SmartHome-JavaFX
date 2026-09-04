package modele.exceptions;

public class PieceIntrouvableException extends Exception {
    public PieceIntrouvableException(String message) {
        super(message);
    }

    public PieceIntrouvableException(String message, Throwable cause) {
        super(message, cause);
    }
}
