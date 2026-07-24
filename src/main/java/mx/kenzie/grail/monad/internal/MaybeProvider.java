package mx.kenzie.grail.monad.internal;

import mx.kenzie.grail.monad.Maybe;

import java.util.function.Supplier;

record MaybeProvider<Type>() implements MonadProvider<Type, Type> {

    @Override
    public MethodHandler handler() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Maybe<Type> createMonad(Class<Type> type, Supplier<Type> supplier) {
        Type value = supplier.get();
        if (value != null)
            return Providers.JUST.create(type, () -> value);
        return Providers.NOTHING.create(type, null);
    }

    @Override
    public Constructor<Type> constructor(Class<Type> type) {
        throw new UnsupportedOperationException();
    }

    record Deep<Type>() implements MonadProvider<Type, Type> {

        @Override
        public MethodHandler handler() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Maybe<Type> createMonad(Class<Type> type, Supplier<Type> supplier) {
            Type value = supplier.get();
            if (value != null)
                return Providers.DEEP_JUST.create((Class<? super Type>) value.getClass(), () -> value);
            return Providers.DEEP_NOTHING.create(type, null);
        }

        @Override
        public Constructor<Type> constructor(Class<Type> type) {
            throw new UnsupportedOperationException();
        }


    }


}
