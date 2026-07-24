package mx.kenzie.grail.monad.internal;

import mx.kenzie.grail.monad.Nothing;
import org.valross.foundation.assembler.tool.ClassFileBuilder;
import org.valross.foundation.assembler.tool.CodeBuilder;
import org.valross.foundation.assembler.tool.MethodBuilder;
import org.valross.foundation.detail.Signature;

import java.lang.reflect.Method;

import static mx.kenzie.grail.monad.internal.MonadCreator.CONDITIONAL_SYNTHETIC;
import static org.valross.foundation.assembler.code.OpCode.*;
import static org.valross.foundation.assembler.tool.Access.FINAL;
import static org.valross.foundation.assembler.tool.Access.PUBLIC;

class NothingHandler implements MethodHandler {

    @Override
    public void write(MonadCreator creator, Method method, ClassFileBuilder writer, org.valross.foundation.detail.Type internal, Signature erasure) {
        MethodBuilder builder = writer.method().signature(erasure).setModifiers(PUBLIC, FINAL, CONDITIONAL_SYNTHETIC);
        Class<?> returnType = method.getReturnType();
        if (returnType == void.class) builder.code().write(RETURN);
        else if (returnType == float.class) builder.code().write(FCONST_0, FRETURN);
        else if (returnType == double.class) builder.code().write(DCONST_0, DRETURN);
        else if (returnType == long.class) builder.code().write(LCONST_0, LRETURN);
        else if (returnType.isPrimitive()) builder.code().write(ICONST_0, IRETURN);
        else builder.code().write(ACONST_NULL, ARETURN);
    }

    @Override
    public void writeGetter(MonadCreator creator, ClassFileBuilder writer, org.valross.foundation.detail.Type internal) {
    }

    static class Deep extends NothingHandler {

        @Override
        public void write(MonadCreator creator, Method method, ClassFileBuilder writer, org.valross.foundation.detail.Type internal, Signature erasure) {
            if (method.getReturnType().isPrimitive()) {
                super.write(creator, method, writer, internal, erasure);
                return;
            }
            MethodBuilder builder = writer.method().signature(erasure).setModifiers(PUBLIC, FINAL, CONDITIONAL_SYNTHETIC);
            Class<?> returnType = method.getReturnType();
            CodeBuilder code = builder.code();
            if (!MonadCreator.isSafeForExtension(returnType)) HandlerHelpers.writeUnwrappableTypeError(code);
            else
                code.write(LDC.value(returnType), INVOKESTATIC.method(Nothing.class, Nothing.class, "deep", Class.class), CHECKCAST.type(returnType), ARETURN);
        }

        @Override
        public void writeGetter(MonadCreator creator, ClassFileBuilder writer, org.valross.foundation.detail.Type internal) {

        }

    }
}
