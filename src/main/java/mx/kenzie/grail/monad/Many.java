package mx.kenzie.grail.monad;

import mx.kenzie.grail.monad.internal.Providers;
import mx.kenzie.grail.monad.internal.ProvidingBox;

import java.lang.reflect.Array;
import java.util.*;
import java.util.function.Function;

@FunctionalInterface
public interface Many<Type> extends Monad<Type> {

    ProvidingBox.Multiple<Object> PROVIDER = Providers.MANY;

    static <Archetype, Type extends Archetype> Many<Archetype> of(Collection<Type> collection, Class<Type> archetype) {
        return PROVIDER.create(archetype, () -> collection);
    }

    @SafeVarargs
    static <Type> Many<Type> of(Collection<Type> collection, Type... __typeHint) {
        return of(collection, (Class<Type>) __typeHint.getClass().getComponentType());
    }

    @SafeVarargs
    static <Type> Many<Type> of(Type... array) {
        Class<Type> type = (Class<Type>) array.getClass().getComponentType();
        return PROVIDER.create(type, () -> Arrays.asList(array));
    }

    static <Type> Many<Type> unvisit(Type monad) {
        if (!(monad instanceof Many<?>)) throw new IllegalArgumentException(monad + " is not a Many");
        return (Many<Type>) monad;
    }

    Collection<Type> getAll();

    @Override
    default Type get() {
        return this.getAll().iterator().next();
    }

    @Override
    default <To> Many<To> bind(Function<? super Type, To> function, To... __typeHint) {
        Collection<Type> value = this.getAll();
        List<To> result = new ArrayList<>();
        for (Type type : value)
            result.add(function.apply(type));
        return () -> result;
    }

    default Type[] toArray(Type... array) {
        Collection<Type> value = this.getAll();
        return value.toArray(array);
    }

    default Type[] toArray(Class<Type> archetype) {
        Type[] array = (Type[]) Array.newInstance(archetype, 0);
        return this.toArray(array);
    }

    default <Container extends Collection<? super Type>> Container toCollection(Function<Collection<Type>, Container> function) {
        return function.apply(this.getAll());
    }

    default List<Type> toList() {
        return this.toCollection(ArrayList::new);
    }

    default Set<Type> toSet() {
        return this.toCollection(HashSet::new);
    }

    default Collection<Type> createBackingCollection() {
        return new ArrayList<>();
    }

}
