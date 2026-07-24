package mx.kenzie.grail.monad;

import java.util.function.Function;

public interface Functor<From, To> extends Function<Monad<From>, Monad<To>> {
}
