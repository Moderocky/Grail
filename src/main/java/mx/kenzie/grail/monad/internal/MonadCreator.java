package mx.kenzie.grail.monad.internal;

import mx.kenzie.grail.internal.ClassDefiner;
import mx.kenzie.grail.internal.SecurityClassLoader;
import mx.kenzie.grail.monad.Monad;
import mx.kenzie.grail.monad.exception.MonadCreationException;
import mx.kenzie.grail.monad.exception.MonadException;
import org.valross.foundation.assembler.tool.Access;
import org.valross.foundation.assembler.tool.ClassFileBuilder;
import org.valross.foundation.detail.Signature;
import org.valross.foundation.detail.Type;

import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

import static org.valross.foundation.detail.Version.JAVA_22;
import static org.valross.foundation.detail.Version.RELEASE;

public class MonadCreator {

    public static boolean $synthesisEnabled = true;
    public static final Access.All CONDITIONAL_SYNTHETIC = () -> $synthesisEnabled ? Access.SYNTHETIC.intValue() : 0;

    private static volatile int counter;
    protected final ClassFileBuilder writer;
    protected final Type internal;
    protected final Class<?> top;
    protected final Class<?>[] interfaces;
    protected final MonadProvider provider;
    protected final Set<Signature> found = new HashSet<>(), visited = new HashSet<>();
    protected ClassDefiner definer = SecurityClassLoader.get();

    protected MonadCreator(MonadProvider provider, String location, Class<?> top, Class<?>... interfaces) {
        this.provider = provider;
        this.writer = new ClassFileBuilder(JAVA_22, RELEASE);
        this.internal = Type.fromInternalName(location);
        this.top = top;
        this.interfaces = interfaces;
    }

    static <Type> MonadProvider.WeakConstructor create(MonadProvider provider, Class<Monad> monadType, Class<Type> type, Class<?>... interfaces) {
        checkSafeForExtension(type);
        return new MonadBuilder<>(monadType, type, interfaces).build(provider);
    }

    public static void checkSafeForExtension(Class<?> type) {
        if (!isSafeForExtension(type)) {
            throw new MonadCreationException("Class '" + type + "' cannot be extended.");
        }
    }

    static boolean isSafeForExtension(Class<?> type) {
        return type != null && !Modifier.isFinal(type.getModifiers());
    }

    static synchronized int count() {
        return counter++;
    }

    @SuppressWarnings("unchecked")
    public <Template> MonadProvider.WeakConstructor<Template, ?> create(ClassLoader loader) {
        final byte[] bytecode = this.writeCode();
        if (!$synthesisEnabled) {
            try (FileOutputStream stream = new FileOutputStream("target/test-classes/" + internal.getSimpleName() + ".class")) {
                stream.write(bytecode);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        }
        final Class<?> type;
        try {
            type = definer.define(loader, internal.getTypeName(), bytecode);
            if (false) // needs to be visible for the catch block, actually thrown by the above
                throw new InvocationTargetException(null);
        } catch (IncompatibleClassChangeError | InvocationTargetException error) {
            throw new MonadCreationException("Unable to define monad for " + top + ".", error);
        }
        assert type != null;
        try {
            Object _ = SecurityClassLoader.get().allocateInstance(type);
        } catch (VerifyError e) {
            throw new MonadCreationException("Unable to define monad for " + top + ".", e);
        }

        return (MonadProvider.Constructor<Template>) supplier -> {
            try {
                Object monad = SecurityClassLoader.get().allocateInstance(type);
                ((InternalMonad<?>) monad).__unit(supplier);
                return (Monad<Template>) monad;
            } catch (Throwable e) {
                throw new MonadException(e);
            }
        };
    }

    private Class<?> superType() {
        return top != null && !top.isInterface() ? top : Object.class;
    }

    protected byte[] writeCode() {
        this.writer.setType(internal);
        this.writer.setSuperType(this.superType());
        this.writer.setInterfaces(this.getInterfaces());
        this.writer.setModifiers(Access.PUBLIC, Access.FINAL, CONDITIONAL_SYNTHETIC);
        this.writer.field().setModifiers(Access.PUBLIC, Access.TRANSIENT, CONDITIONAL_SYNTHETIC)
                .signature(new Signature("supplier", Supplier.class));
//        this.writeConstructor();
        if (top != null && top != Object.class) this.scrapeMethods(top);
        for (final Class<?> template : interfaces) this.scrapeMethods(template);
        MethodHandler handler = this.provider.handler();
        handler.writeInitialiser(this, writer, internal);
        handler.writeBinder(this, writer, internal);
        handler.writeSupplier(this, writer, internal);
        handler.writeGetter(this, writer, internal);
        handler.writeVisitor(this, writer, internal);
        handler.writeSafetyCheck(this, writer, internal);
        handler.writeToString(this, writer, internal);
        return writer.bytecode();
    }

//    private void writeConstructor() {
//        MethodBuilder constructor = this.writer.constructor().setModifiers(Access.PUBLIC, Access.SYNTHETIC).parameters(Supplier.class).returns(void.class);
//        CodeBuilder code = constructor.code();
//        code.write(ALOAD_0, INVOKESPECIAL.constructor(this.superType()));
//        code.write(ALOAD_0, ALOAD_1, PUTFIELD.field(writer, "supplier", Supplier.class));
//        code.write(RETURN);
//    }

    protected Type[] getInterfaces() {
        final Set<Type> types = new HashSet<>();
        if (top.isInterface()) types.add(Type.of(top));
        for (final Class<?> type : interfaces) types.add(Type.of(type));
        return types.toArray(new Type[0]);
    }

    protected void scrapeMethods(Class<?> template) {
        for (final Method method : template.getMethods()) {
            this.scrapeMethod(method);
        }
        for (final Method method : template.getDeclaredMethods()) {
            this.scrapeMethod(method);
        }
    }

    protected void scrapeMethod(Method method) {
        final int modifiers = method.getModifiers();
        if (Monad.class.isAssignableFrom(method.getDeclaringClass())) return;
        if (Object.class == method.getDeclaringClass()) return;
        if (Modifier.isStatic(modifiers)) return;
        if (Modifier.isFinal(modifiers)) return;
        if (Modifier.isPrivate(modifiers)) return;
        if (method.getName().startsWith("__")) return;
        final Signature erasure = new Signature(method);
        if (found.contains(erasure)) return;
        this.found.add(erasure);
        this.writeCaller(method);

    }

    protected void writeCaller(Method method) {
        final Signature erasure = new Signature(method);
        if (visited.contains(erasure)) return;
        visited.add(erasure);
        provider.handler().write(this, method, writer, internal, erasure);
    }

}
