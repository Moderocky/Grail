package mx.kenzie.grail.monad.internal;

import mx.kenzie.grail.monad.Monad;
import mx.kenzie.grail.monad.Nothing;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static mx.kenzie.grail.monad.internal.MonadCreator.isSafeForExtension;

record NothingProvider<Type>(MethodHandler handler,
                             Map<Class<?>, Constructor<?>> cache) implements MonadProvider<Type, Type> {

    public NothingProvider(MethodHandler handler) {
        this(handler, new HashMap<>());
    }

    @Override
    public Nothing<Type> createMonad(Class<Type> type, Supplier<Type> supplier) {
        if (isSafeForExtension(type)) return (Nothing<Type>) this.constructor(type).apply(supplier);
        return new Nothing<>() {
        };
    }

    @Override
    public Constructor<Type> constructor(Class<Type> type) {
        if (cache.containsKey(type)) return (Constructor<Type>) cache.get(type);
        Constructor<Type> constructor = (Constructor<Type>) MonadCreator.create(this, (Class<Monad>) (Object) Nothing.class, type, InternalMonad.class);
        cache.put(type, constructor);
        return constructor;
    }

}
