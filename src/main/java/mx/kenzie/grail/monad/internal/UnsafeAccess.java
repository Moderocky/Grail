package mx.kenzie.grail.monad.internal;

import sun.misc.Unsafe;

import java.lang.reflect.Field;

public class UnsafeAccess implements SilentExceptionThrower {
    static Unsafe unsafe;

    UnsafeAccess() {
        if (unsafe != null) return;
        unsafe = doSilently(() -> {
            final Field field = Unsafe.class.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            return (Unsafe) field.get(null);
        });
        assert unsafe != null;
    }

    @SuppressWarnings("unchecked")
    public <Type> Type allocateInstance(Class<?> type) {
        try {
            return (Type) unsafe.allocateInstance(type);
        } catch (InstantiationException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void throwExceptionSilently(Throwable error) {
        if (unsafe != null) unsafe.throwException(error);
        if (error instanceof RuntimeException tricky) throw tricky;
        if (error instanceof Error tricky) throw tricky;
        throw new Error(error);
    }

    @SafeVarargs
    @Override
    public final <Value> Value doSilently(PrivilegedSupplier<Value> action, Class<?>... hidden) {
        try {
            return action.get();
        } catch (Throwable e) {
            for (Class<?> throwableClass : hidden) {
                if (throwableClass.isInstance(e)) return null;
            }
            this.throwExceptionSilently(e);
        }
        throw new Error(); // unreachable
    }

}
