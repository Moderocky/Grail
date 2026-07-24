package mx.kenzie.grail.monad.internal;

import mx.kenzie.grail.monad.Many;
import org.valross.foundation.assembler.code.AbstractInvokeCode;
import org.valross.foundation.assembler.code.Branch;
import org.valross.foundation.assembler.tool.ClassFileBuilder;
import org.valross.foundation.assembler.tool.CodeBuilder;
import org.valross.foundation.assembler.tool.MethodBuilder;
import org.valross.foundation.detail.Descriptor;
import org.valross.foundation.detail.Signature;
import org.valross.foundation.detail.Type;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Iterator;
import java.util.function.Supplier;

import static mx.kenzie.grail.monad.internal.MonadCreator.CONDITIONAL_SYNTHETIC;
import static org.valross.foundation.assembler.code.OpCode.*;
import static org.valross.foundation.assembler.tool.Access.*;

class ManyHandler implements MethodHandler {

    @Override
    public void writeInitialiser(MonadCreator creator, ClassFileBuilder writer, Type internal) {
        MethodHandler.super.writeInitialiser(creator, writer, internal);
        writer.field().named("componentType").ofType(Class.class).setModifiers(PUBLIC, CONDITIONAL_SYNTHETIC);
        MethodBuilder builder = writer.method().named("__unit").parameters(Class.class).setModifiers(PUBLIC, FINAL, CONDITIONAL_SYNTHETIC);
        builder.code().write(ALOAD_0, ALOAD_1, PUTFIELD.field(internal, "componentType", Class.class), RETURN);
    }

    @Override
    public void writeGetter(MonadCreator creator, ClassFileBuilder writer, Type internal) {
        MethodBuilder builder = writer.method().named("getAll").returns(Collection.class).setModifiers(PUBLIC, FINAL, CONDITIONAL_SYNTHETIC);
        builder.code().write(ALOAD_0, GETFIELD.field(internal, "supplier", Supplier.class), INVOKEINTERFACE.interfaceMethod(Supplier.class, Object.class, "get"), CHECKCAST.type(Collection.class), ARETURN);
    }

    protected void writeForIteration(MonadCreator creator, Method method, ClassFileBuilder writer, Type internal, Signature erasure) {
        MethodBuilder builder = writer.method().signature(erasure).setModifiers(PROTECTED, CONDITIONAL_SYNTHETIC);
        Class<?> superType = method.getDeclaringClass();
        Class<?> returnType = method.getReturnType();
        CodeBuilder code = builder.code();
        Branch start = new Branch(), end = new Branch();
        code.write(start);
        code.write(ALOAD_1, INVOKEINTERFACE.interfaceMethod(Iterator.class, boolean.class, "hasNext"));
        code.write(IFEQ.jump(end));
        if (returnType != void.class) code.write(ALOAD_2);
        code.write(ALOAD_1, INVOKEINTERFACE.interfaceMethod(Iterator.class, Object.class, "next"), CHECKCAST.type(superType));
        int slot = 2;
        Class<?>[] parameterTypes = method.getParameterTypes();
        for (Class<?> type : parameterTypes) {
            code.write(ALOAD.var(type, ++slot));
            if (type == double.class || type == long.class) ++slot;
        }
        AbstractInvokeCode invoker;
        if (superType.isInterface()) invoker = INVOKEINTERFACE;
        else invoker = INVOKEVIRTUAL;
        code.write(invoker.method(superType, returnType, method.getName(), parameterTypes));
        if (returnType != void.class) {
            if (returnType.isPrimitive()) {
                code.write(INVOKESTATIC.method(HandlerHelpers.class, void.class, "add", Collection.class, returnType));
            } else {
                code.write(INVOKESTATIC.method(HandlerHelpers.class, void.class, "add", Collection.class, Object.class));
            }
        }

        code.write(GOTO.jump(start));

        code.write(end);

        if (!returnType.isPrimitive()) {
            code.write(ALOAD_2, LDC.value(returnType));
            code.write(INVOKESTATIC.method(Many.class, Many.class, "of", Collection.class, Class.class), CHECKCAST.type(returnType));
        } else {
            if (returnType == float.class) code.write(FCONST_0);
            else if (returnType == double.class) code.write(DCONST_0);
            else if (returnType == long.class) code.write(LCONST_0);
            else if (returnType != void.class) code.write(ICONST_0);
        }
        code.write(RETURN.type(returnType));
        HandlerHelpers.checkFinalisation(code);
    }

    @Override
    public void write(MonadCreator creator, Method method, ClassFileBuilder writer, Type internal, Signature erasure) {
        Class<?> superType = method.getDeclaringClass();
        Class<?> returnType = method.getReturnType();

        Type[] parameters = Type.parameters(erasure);
        Type[] extended = new Type[parameters.length + 2];
        System.arraycopy(parameters, 0, extended, 2, parameters.length);
        extended[0] = Type.of(Iterator.class);
        extended[1] = Type.of(Collection.class);

        Descriptor descriptor = Descriptor.of(returnType, extended);

        this.writeForIteration(creator, method, writer, internal, new Signature(erasure.name(), descriptor));
        MethodBuilder builder = writer.method().signature(erasure).setModifiers(PUBLIC, FINAL, CONDITIONAL_SYNTHETIC);
        CodeBuilder code = builder.code();

        code.write(ALOAD_0, ALOAD_0, GETFIELD.field(internal, "supplier", Supplier.class), INVOKEINTERFACE.interfaceMethod(Supplier.class, Object.class, "get"), CHECKCAST.type(Collection.class));
        code.write(INVOKEINTERFACE.interfaceMethod(Collection.class, Iterator.class, "iterator"));
        code.write(ALOAD_0, INVOKEINTERFACE.interfaceMethod(Many.class, Collection.class, "createBackingCollection"));
        int slot = 0;
        Class<?>[] parameterTypes = method.getParameterTypes();
        for (Class<?> type : parameterTypes) {
            code.write(ALOAD.var(type, ++slot));
            if (type == double.class || type == long.class) ++slot;
        }
        code.write(INVOKEVIRTUAL.method(internal, returnType, erasure.name(), extended));
        code.write(RETURN.type(returnType));
        HandlerHelpers.checkFinalisation(code);
    }
}
