package mx.kenzie.grail.structure;

import mx.kenzie.grail.monad.Monad;

import java.util.function.Supplier;

public interface Box<Value> extends mx.kenzie.grail.function.Supplier.Safe<Value> {

    static <Value> Box<Value> memoise(Supplier<Value> supplier, boolean threadSafetyRequired) {
        if (supplier == null) return null;
        if (threadSafetyRequired) {
            if (supplier instanceof ThreadSafeMemoisedBox<Value> box) return box;
            return new ThreadSafeMemoisedBox<>(supplier);
        } else if (supplier instanceof MemoisedBox<Value> box) {
            return box;
        }
        return new SimpleMemoisedBox<>(supplier);
    }


    static <Value> Box<Value> memoise(Supplier<Value> supplier) {
        return memoise(supplier, false);
    }


    static <Value> Box<Value> memoise(Value direct) {
        return new SimpleMemoisedBox<>(direct);
    }


    static <Type> Type unbox(Type object) {
        return switch (object) {
            case null -> null;
            case Monad<?> supplier -> (Type) supplier.get();
            case Supplier<?> supplier -> (Type) supplier.get();
            default -> object;
        };
    }

    static <Type> Box<Type> of(Supplier<Type> supplier) {
        if (supplier == null) return null;
        if (supplier instanceof Box) return (Box<Type>) supplier;
        return new OverSupplier<>(supplier);
    }

    static <Type> Box<Type> of(Type value) {
        return () -> value;
    }

}

record OverSupplier<Value>(Supplier<Value> supplier) implements Box<Value> {

    @Override
    public Value get() {
        return supplier.get();
    }
}

abstract class MemoisedBox<Value> implements Box<Value> {
    protected final Supplier<Value> supplier;

    MemoisedBox(Supplier<Value> supplier) {
        this.supplier = supplier;
    }

    @Override
    public String toString() {
        return "() -> ...";
    }

}

class SimpleMemoisedBox<Value> extends MemoisedBox<Value> {

    protected Value value;
    protected boolean seen;

    SimpleMemoisedBox(Supplier<Value> supplier) {
        super(supplier);
    }

    SimpleMemoisedBox(Value object) {
        super(null);
        this.value = object;
        this.seen = true;
    }

    @Override
    public Value get() {
        if (seen) return value;
        this.seen = true;
        return value = supplier.get();
    }

    @Override
    public String toString() {
        if (seen)
            return "() -> " + value;
        return super.toString();
    }
}

class ThreadSafeMemoisedBox<Value> extends MemoisedBox<Value> {

    protected volatile Value value;
    protected volatile boolean seen;

    ThreadSafeMemoisedBox(Supplier<Value> supplier) {
        super(supplier);
    }

    @Override
    public Value get() {
        if (seen) return value;
        synchronized (this) {
            this.seen = true;
            return value = supplier.get();
        }
    }

    @Override
    public String toString() {
        if (seen)
            return "() -> " + value;
        return super.toString();
    }
}