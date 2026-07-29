package mx.kenzie.grail.monad.internal;

import mx.kenzie.grail.structure.Box;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

final class Services {

    private static final Map<Class<? extends Service>, Box<? extends Service>> services = new WeakHashMap<>();

    Services() {
    }

    public static <Kind extends Service> Kind getService(Class<Kind> type) {
        Supplier<? extends Service> serviceSupplier = services.get(type);
        if (serviceSupplier == null) return null;
        return (Kind) serviceSupplier.get();
    }

    public static boolean isServiceRegistered(Class<? extends Service> type) {
        return services.containsKey(type);
    }

    public static <Kind extends Service> Box<Kind> registerSingleService(Class<Kind> type, Kind service) {
        return registerService(type, () -> service);
    }

    public static <Kind extends Service> Box<Kind> registerService(Class<Kind> type, Supplier<Kind> supplier) {
        Box<Kind> box = Box.of(supplier);
        services.put(type, box);
        return box;
    }
}
