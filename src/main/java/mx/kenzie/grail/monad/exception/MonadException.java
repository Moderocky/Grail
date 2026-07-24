package mx.kenzie.grail.monad.exception;

public class MonadException extends RuntimeException {
    public MonadException(String message) {
        super(message);
    }

    public MonadException() {
        super();
    }

    public MonadException(String message, Throwable cause) {
        super(message, cause);
    }

    public MonadException(Throwable cause) {
        super(cause);
    }

    protected MonadException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
