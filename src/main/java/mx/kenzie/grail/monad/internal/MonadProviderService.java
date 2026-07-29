package mx.kenzie.grail.monad.internal;

import mx.kenzie.grail.internal.Service;
import mx.kenzie.grail.monad.Monad;
import mx.kenzie.grail.structure.Box;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class MonadProviderService implements Service {

    static {
        Service.registerService(MonadProviderService.class, Box.memoise(MonadProviderService::new));
    }

    protected final Map<Class<? extends Monad<?>>, ProvidingBox<?, ?>> providers = new HashMap<>();

    protected MonadProviderService() {
    }

    public static <A, B, Provider extends MonadProvider<A, B>> ProvidingBox<A, B> registerProviderFor(Class<?> type, Supplier<Provider> provider) {
        if (!Monad.class.isAssignableFrom(type))
            throw new IllegalArgumentException("Cannot register provider of type " + type);
        ProvidingBox<A, B> box = provider::get;
        MonadProviderService service = Service.getService(MonadProviderService.class);
        assert service != null;
        //noinspection unchecked
        service.put((Class<? extends Monad<?>>) type, box);
        return box;
    }

    public static <A, B, Provider extends MonadProvider<A, B>> ProvidingBox<A, B> registerProviderFor(Class<?> type, Provider provider) {
        return registerProviderFor(type, Box.of(provider));
    }

    public void put(Class<? extends Monad<?>> aClass, ProvidingBox<?, ?> methodProviderSupplier) {
        providers.put(aClass, methodProviderSupplier);
    }

    public <Type, Supplied> ProvidingBox<Type, Supplied> get(Class<? extends Monad<?>> key) {
        //noinspection unchecked
        return (ProvidingBox<Type, Supplied>) providers.get(key);
    }

}