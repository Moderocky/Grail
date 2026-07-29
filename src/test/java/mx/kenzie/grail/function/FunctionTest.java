package mx.kenzie.grail.function;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class FunctionTest {

    @Test
    public void infiniteConsumer() throws Throwable {
        Function.Inductive<?, ? extends Throwable> inductive = Function.infiniteConsumer();
        Function.Inductive<?, ? extends Throwable> applied = inductive.apply(null).apply(null).apply(null).apply(null);
        assertEquals(inductive, applied);
    }

    @Test
    public void testSafe() {
        Function.Safe<Object, String> safe = Object::toString;
        assertEquals("hello", safe.apply("hello"));
        Function<Object, String, RuntimeException> function = Object::toString;
        assertEquals("hello", function.apply("hello"));
    }


}