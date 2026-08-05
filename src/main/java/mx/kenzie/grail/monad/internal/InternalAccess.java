package mx.kenzie.grail.monad.internal;

import mx.kenzie.grail.internal.UnsafeAccess;
import org.valross.foundation.detail.Member;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.security.ProtectionDomain;

@SuppressWarnings("removal")
class InternalAccess extends UnsafeAccess implements SecurityClassLoader {

    static final String LOCATION = "com.sun.proxy";
    Object javaLangAccess;
    Method defineClass;

    InternalAccess() {
        try {
            final Class<?> secrets = Class.forName("jdk.internal.access.SharedSecrets", false,
                    ClassLoader.getSystemClassLoader());
            final Field field = Class.class.getDeclaredField("module");
            this.putSecretField(field, InternalAccess.class, Object.class.getModule());
            final Method getJavaLangAccess = secrets.getDeclaredMethod("getJavaLangAccess");
            getJavaLangAccess.setAccessible(true);
            javaLangAccess = getJavaLangAccess.invoke(null);
            defineClass = javaLangAccess.getClass()
                    .getMethod("defineClass", ClassLoader.class, String.class, byte[].class, ProtectionDomain.class,
                            String.class);
            defineClass.setAccessible(true);
        } catch (Throwable ex) {
            throw new RuntimeException(ex);
        }
    }

    void putSecretField(Field field, Object holder, Object value) {
        unsafe.putObject(holder, unsafe.objectFieldOffset(field), value);
    }


    @Override
    public Module getStrictModule(Class<?> top, Class<?>... interfaces) {
        if (!top.getModule().isExported(top.getPackageName())) return top.getModule();
        for (final Class<?> place : interfaces) {
            if (!place.getModule().isExported(place.getPackageName())) return place.getModule();
        }
        return Member.class.getModule();
    }

    @Override
    public String getStrictPackageName(Class<?> top, Class<?>... interfaces) {
        String namespace = LOCATION + ".mimic";
        if (top != null && !Modifier.isPublic(top.getModifiers())) namespace = top.getPackageName();
        for (final Class<?> place : interfaces) {
            if (!Modifier.isPublic(place.getModifiers())) namespace = place.getPackageName();
        }
        return namespace;
    }

    @Override
    public Class<?> loadClass(ClassLoader loader, String name, byte[] bytes) {
        try {
            return (Class<?>) defineClass.invoke(javaLangAccess, loader, name, bytes, null, "__Monad__");
        } catch (InvocationTargetException | IllegalAccessException e) {
            unsafe.throwException(e);
            return null;
        }
    }

    @Override
    @SuppressWarnings({"unchecked"})
    public <Type> Type define(ClassLoader loader, String name, byte[] bytecode) {
        return (Type) loadClass(loader, name, bytecode);
    }

}
