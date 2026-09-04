package modele.exceptions;

public class AccesRefuseException extends Exception {
    public AccesRefuseException(String message) {
        super(message);
    }

    public AccesRefuseException(String message, Throwable cause) {
        super(message, cause);
    }
}
