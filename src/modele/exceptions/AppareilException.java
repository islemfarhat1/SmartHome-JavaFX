package modele.exceptions;

public class AppareilException extends Exception{
    public AppareilException(String message) {
        super(message);
    }

    public AppareilException(String message, Throwable cause) {
        super(message, cause);
    }
}
