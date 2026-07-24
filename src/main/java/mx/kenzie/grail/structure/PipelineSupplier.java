package mx.kenzie.grail.structure;

import java.util.function.Supplier;

public class PipelineSupplier<Type> implements Box<Type> {

    protected volatile Supplier<Type> source;

    public PipelineSupplier(Supplier<Type> source) {
        this.source = source;
    }

    public PipelineSupplier(Type value) {
        this(() -> value);
    }

    public synchronized void supply(Supplier<Type> source) {
        this.source = source;
    }

    public void supply(Type value) {
        this.supply(() -> value);
    }

    @Override
    public Type get() {
        return source.get();
    }
}
