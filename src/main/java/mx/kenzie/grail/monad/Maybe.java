package mx.kenzie.grail.monad;

import mx.kenzie.grail.monad.internal.Providers;
import mx.kenzie.grail.monad.internal.ProvidingBox;
import mx.kenzie.grail.structure.Box;

import java.util.function.Function;
import java.util.function.Supplier;

public interface Maybe<Type> extends Monad<Type> {

    ProvidingBox.Single<Object> PROVIDER = Providers.MAYBE;
    ProvidingBox.Single<Object> DEEP_PROVIDER = Providers.DEEP_MAYBE;

    static <Type> Maybe<Type> on(Class<Type> archetype, Supplier<Type> supplier) {
        return PROVIDER.create(archetype, supplier);
    }

    static <Type> Maybe<Type> deep(Class<Type> archetype, Supplier<Type> supplier) {
        return DEEP_PROVIDER.create(archetype, supplier);
    }

    @SafeVarargs
    static <Archetype, Type extends Archetype> Maybe<Type> on(Type value, Type... __typeHint) {
        if (value != null) return on((Class<Type>) value.getClass(), (Box<Type>) () -> value);
        Class<Type> type = (Class<Type>) __typeHint.getClass().getComponentType();
        return on(type, Box.of(value));
    }

    @SafeVarargs
    static <Archetype, Type extends Archetype> Maybe<Type> deep(Type value, Type... __typeHint) {
        if (value != null) return deep((Class<Type>) value.getClass(), (Box<Type>) () -> value);
        Class<Type> type = (Class<Type>) __typeHint.getClass().getComponentType();
        return deep(type, Box.of(value));
    }

    @Override
    default <To> Maybe<To> bind(Function<? super Type, To> function, To... __typeHint) {
        Type type = this.get();
        if (type == null) return Nothing.INSTANCE;
        To applied = function.apply(type);
        return () -> applied;
    }

    default boolean isPresent() {
        return this.get() != null;
    }

    @Override
    Type get();


    interface Deep<Type> extends Maybe<Type> {
    }

}