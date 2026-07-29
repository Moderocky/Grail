package mx.kenzie.grail.function;

import java.util.function.Predicate;

/**
 * An advanced edition of Java's function with
 */
@FunctionalInterface
public interface Function<Argument, Result, Problem extends Throwable> {
    Result apply(Argument argument) throws Problem;

    @FunctionalInterface
    interface Modifier<Argument, Problem extends Throwable> extends Function<Argument, Argument, Problem> {

        void modify(Argument argument) throws Problem;

        @Override
        default Argument apply(Argument argument) throws Problem {
            this.modify(argument);
            return argument;
        }

    }

    interface Builder<Argument, Result, Problem extends Throwable> extends Inductive<Argument, Problem> {

        @Override
        Builder<Argument, Result, Problem> apply(Argument argument) throws Problem;

        Result build() throws Problem;

    }

    @FunctionalInterface
    interface Safe<Argument, Result> extends Function<Argument, Result, RuntimeException>, java.util.function.Function<Argument, Result> {
    }

    /// Adapts the function with another execution pathway based on a predicate.
    default Function<Argument, Result, Problem> overload(Predicate<Argument> predicate, Function<? super Argument, Result, Problem> overload) {
        assert predicate != null && overload != null;
        return argument -> {
            if (predicate.test(argument)) return overload.apply(argument);
            else return this.apply(argument);
        };
    }

    /// A mirror of [java.util.function.Function#compose(java.util.function.Function)]
    default <Value> Function<Value, Result, Problem> compose(Function<? super Value, ? extends Argument, ? extends Problem> before) {
        assert before != null;
        return (Value value) -> this.apply(before.apply(value));
    }

    /// A mirror of [java.util.function.Function#andThen(java.util.function.Function)]
    default <Value> Function<Argument, Value, Problem> andThen(Function<? super Result, ? extends Value, ? extends Problem> after) {
        assert after != null;
        return (Argument argument) -> after.apply(this.apply(argument));
    }

    /// A mirror of [java.util.function.Function#identity()]
    static <This, Problem extends Throwable> Function<? extends This, ? extends This, Problem> identity() {
        return same -> same;
    }

    /// Satisfies the transformer for the identity monad.
    /// Inputting any value produces an identity function.
    static <This, Problem extends Throwable> Function<? extends This, Function<? extends This, ? extends This, Problem>, Problem> identityTransformer() {
        return _ -> same -> same;
    }

    /// A function that maps arguments to some form of itself infinitely.
    /// Application always produces a new function with the same signature.
    /// Functions of this kind often represent partial captures (e.g. an addition chain having captured a first argument)
    /// or functions with side effects, e.g. logging.
    @FunctionalInterface
    interface Inductive<Argument, Problem extends Throwable> extends Function<Argument, Inductive<Argument, Problem>, Problem> {

        @Override
        Inductive<Argument, Problem> apply(Argument argument) throws Problem;
    }


    /// A function that consumes arguments and produces itself with no side effects.
    static <This, Problem extends Throwable> Inductive<? extends This, ? extends Problem> infiniteConsumer() {
        class Infinite implements Inductive<This, Problem> {

            @Override
            public Infinite apply(Object object) {
                return this;
            }
        }
        return new Infinite();
    }

    /// A function that returns a universal null value and never throws an exception.
    static <This, Nothing, Problem extends Throwable> Function<This, Nothing, Problem> nullary() {
        return _ -> null;
    }

    /// A function that always returns the same value.
    static <This, Result, Problem extends Throwable> Function<This, Result, Problem> always(Result value) {
        return _ -> value;
    }

}