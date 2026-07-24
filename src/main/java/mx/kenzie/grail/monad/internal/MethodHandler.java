package mx.kenzie.grail.monad.internal;

import mx.kenzie.grail.monad.Monad;
import org.valross.foundation.assembler.tool.ClassFileBuilder;
import org.valross.foundation.assembler.tool.MethodBuilder;
import org.valross.foundation.detail.Signature;
import org.valross.foundation.detail.Type;

import java.lang.reflect.Method;
import java.util.function.Function;
import java.util.function.Supplier;

import static mx.kenzie.grail.monad.internal.MonadCreator.CONDITIONAL_SYNTHETIC;
import static mx.kenzie.grail.monad.internal.MonadCreator.isSafeForExtension;
import static org.valross.foundation.assembler.code.OpCode.*;
import static org.valross.foundation.assembler.tool.Access.FINAL;
import static org.valross.foundation.assembler.tool.Access.PUBLIC;

public interface MethodHandler {
    void write(MonadCreator creator, Method method, ClassFileBuilder writer, Type internal, Signature erasure);

    default void writeVisitor(MonadCreator creator, ClassFileBuilder writer, Type internal) {
        if (isSafeForExtension(creator.top)) {
            MethodBuilder builder = writer.method().named("visit").returns(Object.class).setModifiers(PUBLIC, FINAL, CONDITIONAL_SYNTHETIC);
            builder.code().write(ALOAD_0, ARETURN);
        }
    }

    default void writeSafetyCheck(MonadCreator creator, ClassFileBuilder writer, Type internal) {
        MethodBuilder builder = writer.method().named("isSafeForVisitation").returns(boolean.class).setModifiers(PUBLIC, FINAL, CONDITIONAL_SYNTHETIC);
        builder.code().write(isSafeForExtension(creator.top) ? ICONST_1 : ICONST_0, IRETURN);
    }

    default void writeToString(MonadCreator creator, ClassFileBuilder writer, Type internal) {
        Signature signature = new Signature(String.class, "toString");
        if (creator.visited.add(signature)) {
            MethodBuilder builder = writer.method().signature(signature).setModifiers(PUBLIC, FINAL, CONDITIONAL_SYNTHETIC);
            builder.code().write(LDC.value("Monad () -> ..."), ARETURN);
        }
    }

    default void writeGetter(MonadCreator creator, ClassFileBuilder writer, Type internal) {
        MethodBuilder builder = writer.method().named("get").returns(Object.class).setModifiers(PUBLIC, FINAL, CONDITIONAL_SYNTHETIC);
        builder.code().write(ALOAD_0, GETFIELD.field(internal, "supplier", Supplier.class), INVOKEINTERFACE.interfaceMethod(Supplier.class, Object.class, "get"), ARETURN);
    }

    default void writeInitialiser(MonadCreator creator, ClassFileBuilder writer, Type internal) {
        MethodBuilder builder = writer.method().named("__unit").parameters(Object.class).setModifiers(PUBLIC, FINAL, CONDITIONAL_SYNTHETIC);
        builder.code().write(ALOAD_0, ALOAD_1, CHECKCAST.type(Supplier.class), PUTFIELD.field(internal, "supplier", Supplier.class), RETURN);
    }

    default void writeBinder(MonadCreator creator, ClassFileBuilder writer, Type internal) {
        Class<?> monadType = creator.interfaces[creator.interfaces.length - 1];
        writer.method().named("bind").parameters(Function.class, Object[].class).returns(Monad.class).setModifiers(PUBLIC, FINAL, CONDITIONAL_SYNTHETIC).code().write(ALOAD_0, ALOAD_1, ALOAD_2, INVOKESTATIC.method(Monad.class, Monad.class, "bind", Monad.class, Function.class, Object[].class), ARETURN);
        if (monadType != Monad.class)
            writer.method().named("bind").parameters(Function.class, Object[].class).returns(monadType).setModifiers(PUBLIC, FINAL, CONDITIONAL_SYNTHETIC).code().write(ALOAD_0, ALOAD_1, ALOAD_2, INVOKESTATIC.method(Monad.class, Monad.class, "bind", Monad.class, Function.class, Object[].class), CHECKCAST.type(monadType), ARETURN);
    }

    default void writeSupplier(MonadCreator creator, ClassFileBuilder writer, Type internal) {
        MethodBuilder builder = writer.method().named("__supplier").returns(Supplier.class).setModifiers(PUBLIC, FINAL, CONDITIONAL_SYNTHETIC);
        builder.code().write(ALOAD_0, GETFIELD.field(internal, "supplier", Supplier.class), ARETURN);
    }

}

