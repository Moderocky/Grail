package mx.kenzie.grail.monad.internal;

import mx.kenzie.grail.structure.Box;

import java.util.function.Supplier;

public interface Service {

    static <Kind extends Service> Kind getService(Class<Kind> type) {
        return Services.getService(type);
    }

    static boolean isServiceRegistered(Class<? extends Service> type) {
        return Services.isServiceRegistered(type);
    }

    static <Kind extends Service> Box<Kind> registerSingleService(Class<Kind> type, Kind service) {
        return Services.registerSingleService(type, service);
    }

    static <Kind extends Service> Box<Kind> registerService(Class<Kind> type, Supplier<Kind> supplier) {
        return Services.registerService(type, supplier);
    }

}
