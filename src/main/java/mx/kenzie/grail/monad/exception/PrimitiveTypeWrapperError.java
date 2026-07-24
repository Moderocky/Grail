package mx.kenzie.grail.monad.exception;

public class PrimitiveTypeWrapperError extends MonadError {
    public PrimitiveTypeWrapperError(String message) {
        super(message);
    }

    public PrimitiveTypeWrapperError(Throwable cause) {
        super(cause);
    }

    public PrimitiveTypeWrapperError(String message, Throwable cause) {
        super(message, cause);
    }

    public PrimitiveTypeWrapperError() {
        super();
    }
}
