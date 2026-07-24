package mx.kenzie.grail.monad.internal;

import java.util.function.Supplier;

public interface InternalMonad<Type> {

    default void __unit(Object object) {
    }

    default Supplier<Type> __supplier() {
        throw new UnsupportedOperationException();
    }

}
