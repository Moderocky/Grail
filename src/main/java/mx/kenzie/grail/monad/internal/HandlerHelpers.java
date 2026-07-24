package mx.kenzie.grail.monad.internal;

import mx.kenzie.grail.monad.exception.MonadError;
import mx.kenzie.grail.monad.exception.PrimitiveTypeWrapperError;
import org.valross.foundation.assembler.tool.CodeBuilder;

import java.io.PrintWriter;
import java.util.Collection;

import static org.valross.foundation.assembler.code.OpCode.*;

public final class HandlerHelpers {

    public static void add(Collection collection, Object value) {
        collection.add(value);
    }

    public static void add(Collection collection, int value) {
        collection.add(value);
    }

    public static void add(Collection collection, boolean value) {
        collection.add(value);
    }

    public static void add(Collection collection, byte value) {
        collection.add(value);
    }

    public static void add(Collection collection, char value) {
        collection.add(value);
    }

    public static void add(Collection collection, short value) {
        collection.add(value);
    }

    public static void add(Collection collection, long value) {
        collection.add(value);
    }

    public static void add(Collection collection, float value) {
        collection.add(value);
    }

    public static void add(Collection collection, double value) {
        collection.add(value);
    }

    static void writePrimitiveTypeError(CodeBuilder code) {
        code.write(NEW.type(PrimitiveTypeWrapperError.class), DUP, INVOKESPECIAL.constructor(PrimitiveTypeWrapperError.class));
        code.write(ATHROW);
    }

    static void writeUnwrappableTypeError(CodeBuilder code) {
        code.write(NEW.type(MonadError.class), DUP, LDC.value("Unable to monad-ify type"), INVOKESPECIAL.constructor(MonadError.class, String.class));
        code.write(ATHROW);
    }

    public static void checkFinalisation(CodeBuilder code) {
        if (MonadCreator.$synthesisEnabled) return;
        try {
            code.finalise();
        } catch (Error | RuntimeException throwable) {
            code.vector().print(new PrintWriter(System.err));
            throw throwable;
        }
    }

}
