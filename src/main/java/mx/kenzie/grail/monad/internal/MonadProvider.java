package mx.kenzie.grail.monad.internal;

import mx.kenzie.grail.monad.Monad;

import java.util.function.Function;
import java.util.function.Supplier;

import static mx.kenzie.grail.monad.internal.MonadCreator.isSafeForExtension;

public interface MonadProvider<Value, Supplied> {

    MethodHandler handler();

    default Monad<Value> createMonad(Class<Value> type, Supplier<Supplied> supplier) {
        if (isSafeForExtension(type)) return this.constructor(type).apply(supplier);
        return (Monad) supplier::get;
    }

    WeakConstructor<Value, Supplied> constructor(Class<Value> type);

    default String className() {
        return "Monad";
    }

    interface Constructor<Type> extends WeakConstructor<Type, Type> {

    }

    interface WeakConstructor<Type, Supplied> extends Function<Supplier<Supplied>, Monad<Type>> {

    }

}
