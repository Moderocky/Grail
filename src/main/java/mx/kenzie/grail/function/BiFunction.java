package mx.kenzie.grail.function;

@FunctionalInterface
public interface BiFunction<Arg1, Arg2, Result, Problem extends Throwable> extends MultiFunction<Result, Problem>, Function<Arg1, Function<Arg2, Result, Problem>, Problem> {

    Result apply(Arg1 arg1, Arg2 arg2) throws Problem;

    @Override
    default Function<Arg2, Result, Problem> apply(Arg1 arg1) throws Problem {
        return arg2 -> this.apply(arg1, arg2);
    }

    @Override
    default Result spreadApply(Object... arguments) throws Problem {
        assert arguments != null && arguments.length == 2;
        //noinspection unchecked
        return this.apply((Arg1) arguments[0], (Arg2) arguments[1]);
    }

    default <Hidden extends RuntimeException> BiFunction.Unchecked<Arg1, Arg2, Result, Hidden> hideBoth(Safe<Throwable, Hidden> wrapper) {
        return (first, second) -> {
            try {
                return this.apply(first, second);
            } catch (RuntimeException | Error e) {
                throw e;
            } catch (Throwable e) {
                throw wrapper.apply(e);
            }
        };
    }

    static <Arg1, Arg2, Result, Problem extends Throwable> BiFunction<Arg1, Arg2, Result, Problem> collect(Function<Arg1, Function<Arg2, Result, Problem>, Problem> function) {
        return (arg1, arg2) -> function.apply(arg1).apply(arg2);
    }

    @FunctionalInterface
    interface Unchecked<Arg1, Arg2, Result, Problem extends RuntimeException> extends BiFunction<Arg1, Arg2, Result, Problem>, java.util.function.BiFunction<Arg1, Arg2, Result> {
    }

    @FunctionalInterface
    interface Spreader<Arg1, Arg2, Result, Problem extends Throwable> extends BiFunction<Arg1, Arg2, Result, Problem> {

        @Override
        default Result apply(Arg1 arg1, Arg2 arg2) throws Problem {
            return apply(arg1).apply(arg2);
        }

        Function<Arg2, Result, Problem> apply(Arg1 arg1) throws Problem;

        @Override
        default Result spreadApply(Object... arguments) throws Problem {
            assert arguments != null && arguments.length == 2;
            //noinspection unchecked
            return this.apply((Arg1) arguments[0]).apply((Arg2) arguments[1]);
        }

    }

}
