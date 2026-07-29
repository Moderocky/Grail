package mx.kenzie.grail.monad.internal;

import mx.kenzie.grail.internal.Service;
import mx.kenzie.grail.structure.Box;

import java.util.function.Supplier;

public interface SilentExceptionThrower extends Service {

    Supplier<SilentExceptionThrower> SERVICE = Service.registerService(SilentExceptionThrower.class, Box.memoise(UnsafeAccess::new));

    void throwExceptionSilently(Throwable error);

    <Value> Value doSilently(PrivilegedSupplier<Value> action, Class<?>... hidden);

    interface PrivilegedSupplier<Value> {
        Value get() throws Throwable;
    }

}
