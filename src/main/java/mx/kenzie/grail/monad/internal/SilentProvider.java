package mx.kenzie.grail.monad.internal;

import mx.kenzie.grail.monad.Monad;
import mx.kenzie.grail.monad.Silent;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;
import java.util.function.Supplier;

import static mx.kenzie.grail.monad.internal.MonadCreator.isSafeForExtension;

public record SilentProvider<Type>(MethodHandler handler,
                                   Map<Class<?>, Constructor<?>> cache)
        implements MonadProvider<Type, Type> {

    public SilentProvider(MethodHandler handler) {
        this(handler, new HashMap<>());
    }

    @Override
    public Silent<Type> createMonad(Class<Type> type, Supplier<Type> supplier) {
        if (isSafeForExtension(type)) return (Silent<Type>) this.constructor(type).apply(supplier);
        return supplier::get;
    }

    @Override
    public Constructor<Type> constructor(Class<Type> type) {
        if (cache.containsKey(type)) return (Constructor<Type>) cache.get(type);
        Constructor<Type> constructor = (Constructor<Type>) MonadCreator.create(this, (Class<Monad>) (Object) Silent.class, type, InternalMonad.class);
        cache.put(type, constructor);
        return constructor;
    }

    Class<?>[] getSuppressedExceptions() {
        Stack<Class<?>[]> classes = DataCarrier.stack.get();
        if (classes.isEmpty()) return new Class<?>[0];
        return classes.peek();
    }

    @FunctionalInterface
    public interface Boxed<Archetype> extends ProvidingBox.Single<Archetype> {

        @Override
        SilentProvider<Archetype> get();

        default <Type extends Archetype, Result extends Type> Result create(Class<Type> type, Supplier<Type> supplier, Class<?>... suppressedExceptions) {
            SilentProvider<Archetype> provider = this.get();
            try (var _ = provider.new DataCarrier(suppressedExceptions)) {
                //noinspection unchecked
                return (Result) provider.createMonad((Class<Archetype>) type, (Supplier<Archetype>) supplier);
            }
        }

    }

    public class DataCarrier implements AutoCloseable {
        static final ThreadLocal<Stack<Class<?>[]>> stack = ThreadLocal.withInitial(Stack::new);

        public DataCarrier(Class<?>... suppressedExceptions) {
            stack.get().push(suppressedExceptions);
        }

        @Override
        public void close() {
            stack.get().pop();
        }
    }

}
