package mx.kenzie.grail.function;

import java.util.Objects;

public interface Consumer<Value, Problem extends Throwable> {

    void accept(Value value) throws Problem;

    default Consumer<Value, Problem> andThen(Consumer<? super Value, Problem> after) {
        Objects.requireNonNull(after);
        return (Value value) -> {
            this.accept(value);
            after.accept(value);
        };
    }

    /// Wraps a checked exception during execution.
    default <Hidden extends RuntimeException> Unchecked<Value, Hidden> hide(Function.Safe<Throwable, Hidden> wrapper) {
        return (argument) -> {
            try {
                this.accept(argument);
            } catch (RuntimeException | Error throwable) {
                throw throwable;
            } catch (Throwable e) {
                throw wrapper.apply(e);
            }
        };
    }

    @FunctionalInterface
    interface Unchecked<Argument, Problem extends RuntimeException> extends Consumer<Argument, Problem>, java.util.function.Consumer<Argument> {
    }

}
