package mx.kenzie.grail.monad;

import mx.kenzie.grail.monad.internal.Service;
import mx.kenzie.grail.monad.exception.MonadAccessException;
import mx.kenzie.grail.monad.exception.MonadError;
import mx.kenzie.grail.monad.internal.InternalMonad;
import mx.kenzie.grail.monad.internal.MonadProvider;
import mx.kenzie.grail.monad.internal.MonadProviderService;
import mx.kenzie.grail.monad.internal.ProvidingBox;
import mx.kenzie.grail.structure.Box;

import java.util.function.Function;
import java.util.function.Supplier;

public interface Monad<Type> extends Box<Type> {

    static <Type> Monad<Type> on(Type value) {
        return () -> value;
    }

    static <Type> Monad<Type> on(Supplier<Type> supplier) {
        return supplier::get;
    }

    static <Type> Lazy<Type> lazy(Type value) {
        return new Lazy<>(value);
    }

    static <Type> Lazy<Type> lazy(Supplier<Type> supplier) {
        return new Lazy<>(supplier);
    }

    @SafeVarargs
    static <Type> Nothing<Type> nothing(Type... value) {
        return Nothing.on(value);
    }

    static <Type> Nothing<Type> nothing(Class<Type> type) {
        return Nothing.on(type);
    }

    @SafeVarargs
    static <Type> Nothing<Type> deepNothing(Type... value) {
        return Nothing.deep(value);
    }

    static <Type> Nothing<Type> deepNothing(Class<Type> type) {
        return Nothing.deep(type);
    }

    @SafeVarargs
    static <Type> Maybe<Type> maybe(Type value, Type... __typeHint) {
        return Maybe.on(value, __typeHint);
    }

    @SafeVarargs
    static <Type> Maybe<Type> deepMaybe(Type value, Type... __typeHint) {
        return Maybe.deep(value, __typeHint);
    }


    static <Type> Maybe<Type> maybe(Class<Type> archetype, Supplier<Type> value) {
        return Maybe.on(archetype, value);
    }

    static <Type> Maybe<Type> deepMaybe(Class<Type> archetype, Supplier<Type> value) {
        return Maybe.deep(archetype, value);
    }

    private static Class<? extends Monad<?>> getFirstMonadType(Object object) {
        if (object == null) return null;
        if (!(object instanceof Monad)) return null;
        for (Class<?> anInterface : object.getClass().getInterfaces()) {
            if (Monad.class.isAssignableFrom(anInterface)) return (Class<? extends Monad<?>>) anInterface;
        }
        throw new MonadError(object + " is a monad but does not implement a monad type");
    }

    @SafeVarargs
    static <From, To> Monad<To> boxLikeAsLike(Monad<? super From> initial, Function<? super From, To> function, To... typeHint) {
        Class<? extends Monad<?>> type = getFirstMonadType(initial);
        MonadProviderService service = Service.getService(MonadProviderService.class);
        assert service != null;
        Supplier<? super From> supplier1 = ((InternalMonad) initial).__supplier();
        ProvidingBox<Object, Object> supplier = service.get(type);
        if (supplier == null) throw new MonadAccessException(initial + " is not a registered service");
        Class<To> archetype = (Class<To>) typeHint.getClass().getComponentType();
        final Function stripped = function;
        MonadProvider provider = supplier.get();
        return provider.createMonad(archetype, (Box<To>) () -> (To) stripped.apply(supplier1.get()));
    }

    @SafeVarargs
    static <From, To> Monad<To> bind(Monad<From> from, Function<? super From, To> function, To... __typeHint) {
        return boxLikeAsLike(from, function, __typeHint);
    }

    static <Type> Monad<Type> unvisit(Type value) {
        if (value == null) return Monad.nothing(value);
        if (value instanceof Monad) return (Monad<Type>) value;
        throw new MonadError(value + " is not a monad");
    }

    default <To> Monad<To> bind(Function<? super Type, To> function, To... __typeHint) {
        Type value = this.get();
        if (value == null) return () -> null;
        To applied = function.apply(value);
        return () -> applied;
    }

    default Maybe<Type> maybe(Class<Type> archetype) {
        return Maybe.on(archetype, this);
    }

    default Type maybeVisit(Class<Type> archetype) {
        return this.maybe(archetype).visit();
    }

    default Type maybeVisit(Type... __typeHint) {
        Class<Type> archetype = (Class<Type>) __typeHint.getClass().getComponentType();
        return this.maybe(archetype).visit();
    }

    default Type visit() throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    default boolean isSafeForVisitation() {
        return false;
    }

    @Override
    Type get();

}
