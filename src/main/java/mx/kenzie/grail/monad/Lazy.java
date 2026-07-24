package mx.kenzie.grail.monad;

import java.util.function.Function;
import java.util.function.Supplier;

public record Lazy<Type>(Supplier<Type> supplier) implements Monad<Type> {

    public Lazy(Type value) {
        this(() -> value);
    }

    @Override
    public Type get() {
        return supplier.get();
    }

    @Override
    @SafeVarargs
    public final <To> Lazy<To> bind(Function<? super Type, To> function, To... __typeHint) {
        return new Lazy<>(() -> function.apply(supplier.get()));
    }

}
