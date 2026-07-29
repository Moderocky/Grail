package mx.kenzie.grail.monad.internal;

import mx.kenzie.grail.internal.Service;
import mx.kenzie.grail.structure.Box;

public interface SecurityClassLoader extends ClassDefiner, Service {

    Box<SecurityClassLoader> INTERNAL = Service.registerService(SecurityClassLoader.class, Box.memoise(InternalAccess::new));

    static SecurityClassLoader get() {
        return SecurityClassLoader.INTERNAL.get();
    }

    <Type> Type allocateInstance(Class<?> type);

    Module getStrictModule(Class<?> top, Class<?>... interfaces);

    String getStrictPackageName(Class<?> top, Class<?>... interfaces);

    Class<?> loadClass(ClassLoader loader, String name, byte[] bytes);
}
