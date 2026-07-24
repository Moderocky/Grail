package mx.kenzie.grail.monad.internal;

import mx.kenzie.grail.structure.Box;

import java.util.Collection;
import java.util.function.Supplier;

public interface ProvidingBox<Archetype, SuppliedType> extends Box<MonadProvider<Archetype, SuppliedType>> {

    default <Provider extends MonadProvider<? super Archetype, ? super SuppliedType>> Provider getCast() {
        //noinspection unchecked
        return (Provider) this.get();
    }

    interface Single<Archetype> extends ProvidingBox<Archetype, Archetype> {
        default <Type extends Archetype, Result extends Type> Result create(Class<Type> type, Supplier<Type> supplier) {
            //noinspection unchecked
            return (Result) this.get().createMonad((Class<Archetype>) type, (Supplier<Archetype>) supplier);
        }

    }

    interface Multiple<Archetype> extends ProvidingBox<Archetype, Collection<Archetype>> {
        default <Type extends Archetype, Result extends Type> Result create(Class<Type> type, Supplier<Collection<Type>> supplier) {
            //noinspection unchecked
            return (Result) this.get().createMonad((Class<Archetype>) type, (Supplier<Collection<Archetype>>) (Object) supplier);
        }

    }


}
