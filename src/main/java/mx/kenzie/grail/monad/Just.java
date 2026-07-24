package mx.kenzie.grail.monad;

import mx.kenzie.grail.monad.internal.Providers;
import mx.kenzie.grail.monad.internal.ProvidingBox;
import mx.kenzie.grail.structure.Box;

import java.util.function.Function;
import java.util.function.Supplier;

@FunctionalInterface
public interface Just<Type> extends Maybe<Type> {

    ProvidingBox.Single<Object> PROVIDER = Providers.JUST;
    ProvidingBox.Single<Object> DEEP_PROVIDER = Providers.DEEP_JUST;

    static <Type> Maybe<Type> on(Class<Type> archetype, Type value) {
        return on(archetype, (Box<Type>) () -> value);
    }

    static <Type> Maybe<Type> on(Class<Type> archetype, Supplier<Type> supplier) {
        return PROVIDER.create(archetype, supplier);
    }

    static <Type> Maybe<Type> deep(Class<Type> archetype, Type value) {
        return deep(archetype, (Box<Type>) () -> value);
    }

    static <Type> Maybe<Type> deep(Class<Type> archetype, Supplier<Type> supplier) {
        return DEEP_PROVIDER.create(archetype, supplier);
    }

    @SafeVarargs
    static <Archetype, Type extends Archetype> Just<Type> on(Type value, Type... __typeHint) {
        if (value == null) throw new NullPointerException();
        return (Just<Type>) Maybe.on(value, __typeHint);
    }

    @Override
    default <To> Maybe<To> bind(Function<? super Type, To> function, To... __typeHint) {
        To applied = function.apply(this.get());
        if (applied == null) return Nothing.INSTANCE;
        return (Just<To>) () -> applied;
    }


    interface Deep<Type> extends Just<Type> {
    }

}


