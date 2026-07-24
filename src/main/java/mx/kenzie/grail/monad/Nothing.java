package mx.kenzie.grail.monad;

import mx.kenzie.grail.monad.internal.Providers;
import mx.kenzie.grail.monad.internal.ProvidingBox;

import java.util.function.Function;

public interface Nothing<Type> extends Maybe<Type> {

    Nothing INSTANCE = new Nothing<>() {
    };

    ProvidingBox.Single<Object> PROVIDER = Providers.NOTHING;
    ProvidingBox.Single<Object> DEEP_PROVIDER = Providers.DEEP_NOTHING;

    static <Archetype, Type extends Archetype> Nothing<Type> on(Class<Archetype> archetype) {
        return PROVIDER.create(archetype, null);
    }

    @SafeVarargs
    static <Archetype, Type extends Archetype> Nothing<Type> on(Type... values) {
        Class<Type> type = (Class<Type>) values.getClass().getComponentType();
        return on(type);
    }

    static <Archetype, Type extends Archetype> Nothing<Type> deep(Class<Archetype> archetype) {
        return DEEP_PROVIDER.create(archetype, null);
    }


    @SafeVarargs
    static <Archetype, Type extends Archetype> Nothing<Type> deep(Type... values) {
        Class<Type> type = (Class<Type>) values.getClass().getComponentType();
        return deep(type);
    }

    @Override
    default <To> Nothing<To> bind(Function<? super Type, To> function, To... __typeHint) {
        return INSTANCE;
    }

    @Override
    default boolean isPresent() {
        return false;
    }

    @Override
    default Type get() {
        return null;
    }


    interface Deep<Type> extends Nothing<Type>, Monad<Type> {

        static <Archetype, Type extends Archetype> Nothing<Type> on(Class<Archetype> archetype) {
            return Nothing.deep(archetype);
        }


        @SafeVarargs
        static <Archetype, Type extends Archetype> Nothing<Type> on(Type... values) {
            Class<Type> type = (Class<Type>) values.getClass().getComponentType();
            return Nothing.deep(type);
        }
    }

}

