package mx.kenzie.grail.monad.internal;

import org.valross.foundation.assembler.code.AbstractInvokeCode;
import org.valross.foundation.assembler.code.Branch;
import org.valross.foundation.assembler.tool.ClassFileBuilder;
import org.valross.foundation.assembler.tool.CodeBuilder;
import org.valross.foundation.assembler.tool.MethodBuilder;
import org.valross.foundation.detail.Signature;
import org.valross.foundation.detail.Type;

import java.lang.reflect.Method;
import java.util.function.Supplier;

import static mx.kenzie.grail.monad.internal.MonadCreator.CONDITIONAL_SYNTHETIC;
import static org.valross.foundation.assembler.code.OpCode.*;
import static org.valross.foundation.assembler.tool.Access.FINAL;
import static org.valross.foundation.assembler.tool.Access.PUBLIC;

class SilentHandler implements MethodHandler {

    protected void writeExceptionsMethod(MonadCreator creator, ClassFileBuilder writer, Type internal) {
        MethodBuilder builder = writer.method().named("getSuppressedExceptions").returns(Class[].class).setModifiers(PUBLIC, FINAL, CONDITIONAL_SYNTHETIC);
        CodeBuilder code = builder.code();
        Class<?>[] suppressedExceptions = Providers.SILENT.get().getSuppressedExceptions();
        code.write(BIPUSH.value(suppressedExceptions.length), ANEWARRAY.type(Class.class));
        for (int i = 0; i < suppressedExceptions.length; i++) {
            code.write(DUP, BIPUSH.value(i), LDC.value(suppressedExceptions[i]), AASTORE);
        }
        code.write(ARETURN);
    }

    @Override
    public void writeInitialiser(MonadCreator creator, ClassFileBuilder writer, Type internal) {
        this.writeExceptionsMethod(creator, writer, internal);
        MethodHandler.super.writeInitialiser(creator, writer, internal);
    }

    @Override
    public void write(MonadCreator creator, Method method, ClassFileBuilder writer, Type internal, Signature erasure) {
        MethodBuilder builder = writer.method().signature(erasure).setModifiers(PUBLIC, FINAL, CONDITIONAL_SYNTHETIC);
        Class<?> superType = method.getDeclaringClass();
        Class<?> returnType = method.getReturnType();
        CodeBuilder code = builder.code();
        Branch start = new Branch(), end = new Branch(), handler = new Branch();
        Class<?>[] suppressedExceptions = Providers.SILENT.get().getSuppressedExceptions();
        for (Class<?> suppressedException : suppressedExceptions) {
            code.tryCatchSection(start, end, handler, suppressedException);
        }
        code.write(ALOAD_0, INVOKEINTERFACE.interfaceMethod(Supplier.class, Object.class, "get"), CHECKCAST.type(superType));
        code.write(start);
        int slot = 0;
        Class<?>[] parameterTypes = method.getParameterTypes();
        for (Class<?> type : parameterTypes) {
            code.write(ALOAD.var(type, ++slot));
            if (type == double.class || type == long.class) ++slot;
        }
        AbstractInvokeCode invoker;
        if (superType.isInterface()) invoker = INVOKEINTERFACE;
        else invoker = INVOKEVIRTUAL;
        code.write(invoker.method(superType, returnType, method.getName(), parameterTypes), end, RETURN.type(returnType));
        code.write(handler, POP);
        if (returnType == void.class) builder.code().write(RETURN);
        else if (returnType == float.class) builder.code().write(FCONST_0, FRETURN);
        else if (returnType == double.class) builder.code().write(DCONST_0, DRETURN);
        else if (returnType == long.class) builder.code().write(LCONST_0, LRETURN);
        else if (returnType.isPrimitive()) builder.code().write(ICONST_0, IRETURN);
        else builder.code().write(ACONST_NULL, ARETURN);
    }

}
