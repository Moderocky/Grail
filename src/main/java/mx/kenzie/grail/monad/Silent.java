package mx.kenzie.grail.monad;

import mx.kenzie.grail.monad.internal.SilentExceptionThrower;
import mx.kenzie.grail.monad.internal.Providers;
import mx.kenzie.grail.monad.internal.SilentProvider;

import java.util.function.Function;
import java.util.function.Supplier;

public interface Silent<Type> extends Monad<Type> {

    SilentProvider.Boxed<Object> PROVIDER = Providers.SILENT;

    static <Type> Silent<Type> of(Class<Type> archetype, Supplier<Type> value, Class<?>... suppressedExceptions) {
        return PROVIDER.create(archetype, value, suppressedExceptions);
    }

    static <Type> Silent<Type> value(Class<Type> archetype, Type value, Class<?>... suppressedExceptions) {
        return of(archetype, (Supplier<Type>) () -> value, suppressedExceptions);
    }

    static <Type> Silent<Type> value(Type value, Class<?>... suppressedExceptions) {
        if (value == null) throw new NullPointerException();
        return of(((Class<Type>) value.getClass()), () -> value, suppressedExceptions);
    }

    @SafeVarargs
    static <Type> Silent<Type> wrap(Type value, Class<? extends Throwable>... suppressedExceptions) {
        if (value == null) throw new NullPointerException();
        return new SimpleSilent<>(value, (Class<Throwable>[]) suppressedExceptions);
    }

    @Override
    default <To> Silent<To> bind(Function<? super Type, To> function, To... __typeHint) {
        return this.bind((PrivilegedFunction<? super Type, To>) function::apply);
    }

    default <To> Silent<To> bind(PrivilegedFunction<? super Type, To> function) {
        Class<Throwable>[] hidden = this.getSuppressedExceptions();
        To done = SilentExceptionThrower.SERVICE.get().doSilently(() -> {
            Type value = this.get();
            if (value == null) return null;
            return function.apply(value);
        }, hidden);
        return new SimpleSilent<>(done, hidden);
    }

    default Class<Throwable>[] getSuppressedExceptions() {
        return new Class[0];
    }

    interface PrivilegedFunction<From, To> {

        To apply(From from) throws Throwable;

    }

}

record SimpleSilent<Type>(Type get, Class<Throwable>[] getSuppressedExceptions) implements Silent<Type> {
}
