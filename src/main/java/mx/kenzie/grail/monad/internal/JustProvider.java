package mx.kenzie.grail.monad.internal;

import mx.kenzie.grail.monad.Just;
import mx.kenzie.grail.monad.Monad;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static mx.kenzie.grail.monad.internal.MonadCreator.isSafeForExtension;

record JustProvider<Type>(MethodHandler handler,
                          Map<Class<?>, Constructor<?>> cache)
        implements MonadProvider<Type, Type> {

    public JustProvider(MethodHandler handler) {
        this(handler, new HashMap<>());
    }

    @Override
    public Just<Type> createMonad(Class<Type> type, Supplier<Type> supplier) {
        if (isSafeForExtension(type)) return (Just<Type>) this.constructor(type).apply(supplier);
        return supplier::get;
    }

    @Override
    public Constructor<Type> constructor(Class<Type> type) {
        if (cache.containsKey(type)) return (Constructor<Type>) cache.get(type);
        Constructor<Type> constructor = (Constructor<Type>) MonadCreator.create(this, (Class<Monad>) (Object) Just.class, type, InternalMonad.class);
        cache.put(type, constructor);
        return constructor;
    }

}
