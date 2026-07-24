package mx.kenzie.grail.monad.internal;

import mx.kenzie.grail.monad.Just;
import mx.kenzie.grail.monad.Maybe;
import org.valross.foundation.assembler.code.AbstractInvokeCode;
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

class JustHandler implements MethodHandler {

    @Override
    public void write(MonadCreator creator, Method method, ClassFileBuilder writer, org.valross.foundation.detail.Type internal, Signature erasure) {
        MethodBuilder builder = writer.method().signature(erasure).setModifiers(PUBLIC, FINAL, CONDITIONAL_SYNTHETIC);
        Class<?> superType = method.getDeclaringClass();
        Class<?> returnType = method.getReturnType();
        CodeBuilder code = builder.code();
        code.write(ALOAD_0, INVOKEINTERFACE.interfaceMethod(Supplier.class, Object.class, "get"), CHECKCAST.type(superType));
        int slot = 0;
        Class<?>[] parameterTypes = method.getParameterTypes();
        for (Class<?> type : parameterTypes) {
            code.write(ALOAD.var(type, ++slot));
            if (type == double.class || type == long.class) ++slot;
        }
        AbstractInvokeCode invoker;
        if (superType.isInterface()) invoker = INVOKEINTERFACE;
        else invoker = INVOKEVIRTUAL;
        code.write(invoker.method(superType, returnType, method.getName(), parameterTypes), RETURN.type(returnType));
    }

    static class Deep extends JustHandler {
        @Override
        public void write(MonadCreator creator, Method method, ClassFileBuilder writer, Type internal, Signature erasure) {
            MethodBuilder builder = writer.method().signature(erasure).setModifiers(PUBLIC, FINAL, CONDITIONAL_SYNTHETIC);
            Class<?> superType = method.getDeclaringClass();
            Class<?> returnType = method.getReturnType();
            CodeBuilder code = builder.code();

            if (!returnType.isPrimitive()) code.write(LDC.value(returnType));
            code.write(ALOAD_0, INVOKEINTERFACE.interfaceMethod(Supplier.class, Object.class, "get"), CHECKCAST.type(superType));
            int slot = 0;
            Class<?>[] parameterTypes = method.getParameterTypes();
            for (Class<?> type : parameterTypes) {
                code.write(ALOAD.var(type, ++slot));
                if (type == double.class || type == long.class) ++slot;
            }
            AbstractInvokeCode invoker;
            if (superType.isInterface()) invoker = INVOKEINTERFACE;
            else invoker = INVOKEVIRTUAL;
            code.write(invoker.method(superType, returnType, method.getName(), parameterTypes));
            if (!returnType.isPrimitive()) {
                code.write(INVOKESTATIC.method(Just.class, Maybe.class, "on", Class.class, Object.class), CHECKCAST.type(returnType));
            }
            code.write(RETURN.type(returnType));
        }
    }
}
