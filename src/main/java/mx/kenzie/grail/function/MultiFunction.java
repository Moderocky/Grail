package mx.kenzie.grail.function;

@FunctionalInterface
public interface MultiFunction<Result, Problem extends Throwable> {
    Result spreadApply(Object... arguments) throws Problem;
}
