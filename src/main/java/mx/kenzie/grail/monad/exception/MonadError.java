package mx.kenzie.grail.monad.exception;

public class MonadError extends Error {
    public MonadError(String message) {
        super(message);
    }

    public MonadError(Throwable cause) {
        super(cause);
    }

    public MonadError(String message, Throwable cause) {
        super(message, cause);
    }

    public MonadError() {
        super();
    }
}
