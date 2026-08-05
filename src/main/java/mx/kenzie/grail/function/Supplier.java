package mx.kenzie.grail.function;

/// An advanced edition of Java's supplier with the capacity to
/// throw exceptions.
@FunctionalInterface
public interface Supplier<Value, Problem extends Throwable> {

    Value get() throws Problem;

    default <UncheckedCast> Supplier<UncheckedCast, Problem> uncheckResult() {
        //noinspection unchecked
        return (Supplier<UncheckedCast, Problem>) this;
    }

    default Supplier.Safe<Value> hide() {
        return this.hide(RuntimeException::new)::get;
    }

    default Supplier<Value, Problem> memoise() {
        return this.memoise(false);
    }

    default Supplier<Value, Problem> memoise(boolean threadSafetyRequired) {
        if (threadSafetyRequired) {
            if (this instanceof MemoisedSupplier<Value, Problem> supplier) {
                if (supplier.isThreadSafe()) return supplier;
                return new ThreadSafeMemoisedSupplier<>(supplier);
            }
            return new ThreadSafeMemoisedSupplier<>(this);
        }
        if (this instanceof MemoisedSupplier<Value, Problem> supplier)
            return supplier;
        return new SimpleMemoisedSupplier<>(this);
    }

    default <Hidden extends RuntimeException> Supplier<Value, Hidden> hide(Function.Safe<Throwable, Hidden> wrapper) {
        return () -> {
            try {
                return Supplier.this.get();
            } catch (RuntimeException | Error throwable) {
                throw throwable;
            } catch (Throwable e) {
                throw wrapper.apply(e);
            }
        };
    }

    @FunctionalInterface
    interface Safe<Value> extends Supplier<Value, RuntimeException>, java.util.function.Supplier<Value> {
        @Override
        default <UncheckedCast> Supplier.Safe<UncheckedCast> uncheckResult() {
            //noinspection unchecked
            return (Supplier.Safe<UncheckedCast>) this;
        }
    }

    static <Value, Problem extends Throwable, Suppressor extends Throwable> Value get(Supplier<Value, Problem> supplier, Function<Problem, Suppressor, RuntimeException> errorWrapper) throws Suppressor {
        try {
            return supplier.get();
        } catch (Throwable e) {
            throw errorWrapper.uncheckArgument().apply(e);
        }
    }

    static <Value, Problem extends Throwable> Value get(Supplier<Value, Problem> supplier) throws Problem {
        return supplier.get();
    }

    static <Value, Problem extends Throwable> Supplier<Value, Problem> memoise(Supplier<Value, Problem> supplier) {
        return supplier.memoise();
    }

    static <Value, Problem extends Throwable> Supplier<Value, Problem> supply(Supplier<Value, Problem> supplier) {
        return supplier;
    }

    static <Value, Problem extends Throwable> Supplier<Value, Problem> supply(Value value) {
        return () -> value;
    }

}


abstract class MemoisedSupplier<Value, Problem extends Throwable> implements Supplier<Value, Problem> {
    protected final Supplier<Value, Problem> supplier;

    MemoisedSupplier(Supplier<Value, Problem> supplier) {
        this.supplier = supplier;
    }

    protected boolean isThreadSafe() {
        return false;
    }

    @Override
    public String toString() {
        return "() -> ...";
    }

    protected abstract boolean seen();

    protected abstract Value known();

}

class SimpleMemoisedSupplier<Value, Problem extends Throwable> extends MemoisedSupplier<Value, Problem> {

    protected Value value;
    protected boolean seen, threadSafe;

    SimpleMemoisedSupplier(MemoisedSupplier<Value, Problem> supplier) {
        super(supplier.supplier);
        this.seen = supplier.seen();
        this.value = supplier.known();
        this.threadSafe = seen || supplier.isThreadSafe();
    }

    SimpleMemoisedSupplier(Supplier<Value, Problem> supplier) {
        super(supplier);
    }

    SimpleMemoisedSupplier(Value object) {
        super(null);
        this.value = object;
        this.seen = true;
        this.threadSafe = true;
    }

    @Override
    public Value get() throws Problem {
        if (seen) return value;
        this.seen = true;
        return value = supplier.get();
    }

    @Override
    protected boolean isThreadSafe() {
        return threadSafe;
    }

    @Override
    public String toString() {
        if (seen)
            return "() -> " + value;
        return super.toString();
    }

    @Override
    protected boolean seen() {
        return seen;
    }

    @Override
    protected Value known() {
        return value;
    }
}

class ThreadSafeMemoisedSupplier<Value, Problem extends Throwable> extends MemoisedSupplier<Value, Problem> {

    protected volatile Value value;
    protected volatile boolean seen;

    ThreadSafeMemoisedSupplier(MemoisedSupplier<Value, Problem> supplier) {
        super(supplier.supplier);
        this.seen = supplier.seen();
        this.value = supplier.known();
    }

    ThreadSafeMemoisedSupplier(Supplier<Value, Problem> supplier) {
        super(supplier);
    }

    ThreadSafeMemoisedSupplier(Value object) {
        super(null);
        this.value = object;
        this.seen = true;
    }

    @Override
    public Value get() throws Problem {
        if (seen) return value;
        synchronized (this) {
            this.seen = true;
            return value = supplier.get();
        }
    }

    @Override
    protected boolean isThreadSafe() {
        return true;
    }

    @Override
    public String toString() {
        if (seen)
            return "() -> " + value;
        return super.toString();
    }

    @Override
    protected boolean seen() {
        return seen;
    }

    @Override
    protected Value known() {
        return value;
    }

}


