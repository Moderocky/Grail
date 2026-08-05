package mx.kenzie.grail.function;

@FunctionalInterface
public interface BiConsumer<Value1, Value2, Problem extends Throwable> extends Function<Value1, Consumer<Value2, Problem>, Problem> {

    void accept(Value1 first, Value2 second) throws Problem;

    @Override
    default Consumer<Value2, Problem> apply(Value1 value1) throws Problem {
        return value -> this.accept(value1, value);
    }

    default <Hidden extends RuntimeException> Unchecked<Value1, Value2, Hidden> hideBoth(Safe<Throwable, Hidden> wrapper) {
        return (first, second) -> {
            try {
                this.accept(first, second);
            } catch (RuntimeException | Error e) {
                throw e;
            } catch (Throwable e) {
                throw wrapper.apply(e);
            }
        };
    }

    @FunctionalInterface
    interface Unchecked<Value1, Value2, Problem extends RuntimeException> extends java.util.function.BiConsumer<Value1, Value2>, java.util.function.Function<Value1, Consumer<Value2, Problem>>, BiConsumer<Value1, Value2, Problem>, Function.Unchecked<Value1, Consumer<Value2, Problem>, Problem> {

        @Override
        default Consumer<Value2, Problem> apply(Value1 value1) {
            return BiConsumer.super.apply(value1);
        }
    }

    @FunctionalInterface
    interface Spreader<Value1, Value2, Problem extends Throwable> extends BiConsumer<Value1, Value2, Problem> {

        @Override
        default void accept(Value1 first, Value2 second) throws Problem {
            this.apply(first).accept(second);
        }

        Consumer<Value2, Problem> apply(Value1 value1) throws Problem;

    }

}
