package mx.kenzie.grail.monad.exception;

public class MonadCreationException extends MonadException {
    public MonadCreationException(String message, Throwable cause) {
        super(message, cause);
    }

    public MonadCreationException() {
        super();
    }

    public MonadCreationException(String message) {
        super(message);
    }
}
