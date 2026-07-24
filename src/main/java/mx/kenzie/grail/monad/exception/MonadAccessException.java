package mx.kenzie.grail.monad.exception;

public class MonadAccessException extends MonadException {
    public MonadAccessException(String message) {
        super(message);
    }

    public MonadAccessException() {
        super();
    }

    public MonadAccessException(String message, Throwable cause) {
        super(message, cause);
    }

    public MonadAccessException(Throwable cause) {
        super(cause);
    }

    protected MonadAccessException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
