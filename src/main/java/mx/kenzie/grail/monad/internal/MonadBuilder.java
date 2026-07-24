package mx.kenzie.grail.monad.internal;

import mx.kenzie.grail.internal.ClassDefiner;
import mx.kenzie.grail.internal.SecurityClassLoader;
import mx.kenzie.grail.monad.Monad;
import org.valross.foundation.detail.Signature;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.security.PrivilegedAction;
import java.util.ArrayList;
import java.util.List;

class MonadBuilder<Template> {

    protected Class<Template> top;
    protected Class<? extends Monad> monadType;
    protected Class<?>[] interfaces;
    protected int index;
    protected ClassDefiner definer;

    public MonadBuilder(Class<? extends Monad> monadType, Class<Template> top, Class<?>... interfaces) {
        this.top = top;
        this.interfaces = new Class[interfaces.length + 1];
        this.monadType = monadType;
        System.arraycopy(interfaces, 0, this.interfaces, 0, interfaces.length);
        this.interfaces[interfaces.length] = monadType;
    }

    public MonadBuilder<Template> definer(ClassDefiner definer) {
        this.definer = definer;
        return this;
    }

    @SuppressWarnings("removal")
    public MonadProvider.WeakConstructor<Template, ?> build(MonadProvider provider) {
        final int index = MonadCreator.count();
        final String name;
        if (definer != null && definer.getPackage() != null) name = definer.getPackage();
        else name = SecurityClassLoader.get().getStrictPackageName(top, interfaces);
        final Module module = SecurityClassLoader.get().getStrictModule(top, interfaces);
        final String path = name.replace('.', '/') + '/' + provider.className() + "_" + index;
        final PrivilegedAction<ClassLoader> action = module::getClassLoader;
        final ClassLoader loader = java.security.AccessController.doPrivileged(action);
        final MonadCreator generator = new MonadCreator(provider, path, top, interfaces);
        if (definer != null) generator.definer = definer;
        return generator.create(loader);
    }

    protected List<Signature> scrapeMethods(Class<?> template) {
        final List<Signature> methods = new ArrayList<>();
        for (final Method method : template.getMethods()) {
            if (Modifier.isStatic(method.getModifiers())) continue;
            if (Modifier.isFinal(method.getModifiers())) continue;
            if (Modifier.isPrivate(method.getModifiers())) continue;
            final Signature erasure = new Signature(method);
            methods.add(erasure);
        }
        return methods;
    }

}
