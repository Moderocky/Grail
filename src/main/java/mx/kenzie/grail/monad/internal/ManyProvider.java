package mx.kenzie.grail.monad.internal;

import mx.kenzie.grail.monad.Many;
import mx.kenzie.grail.monad.Monad;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static mx.kenzie.grail.monad.internal.MonadCreator.isSafeForExtension;

record ManyProvider<Value, Supplied extends Collection<Value>>(MethodHandler handler,
                                                               Map<Class<?>, WeakConstructor<?, ?>> cache) implements MonadProvider<Value, Supplied> {

    public ManyProvider(MethodHandler handler) {
        this(handler, new HashMap<>());
    }

    @Override
    public Many<Value> createMonad(Class<Value> type, Supplier<Supplied> supplier) {
        if (isSafeForExtension(type)) return (Many<Value>) this.constructor(type).apply(supplier);
        return supplier::get;
    }

    @Override
    public WeakConstructor<Value, Supplied> constructor(Class<Value> type) {
        if (cache.containsKey(type)) return (WeakConstructor<Value, Supplied>) cache.get(type);
        WeakConstructor<Value, Supplied> constructor = MonadCreator.create(this, (Class<Monad>) (Object) Many.class, type, InternalMonad.class, InternalManyMonad.class);
        WeakConstructor<Value, Supplied> fixed = (x) -> {
            Monad<Value> apply = constructor.apply(x);
            ((InternalManyMonad<?>) apply).__unit(type);
            return apply;
        };
        cache.put(type, fixed);
        return fixed;
    }

}
