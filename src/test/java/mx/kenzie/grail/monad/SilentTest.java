package mx.kenzie.grail.monad;

import mx.kenzie.grail.monad.internal.MonadCreator;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

public class SilentTest {

    @BeforeClass
    public static void beforeClass() {
        MonadCreator.$synthesisEnabled = false;
    }

    @Test
    public void testComplex() {
        Silent<CharSequence> silent = Silent.value(CharSequence.class, "", IndexOutOfBoundsException.class);
        CharSequence visit = silent.visit();
        char c = visit.charAt(2);
        assertEquals(0, c);
    }

    @Test
    public void testSilent() {
        Silent<String> silent = Silent.wrap("", IndexOutOfBoundsException.class);
        Silent<Character> _ = silent.bind(s -> s.charAt(2));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSilentStillThrowsError() {
        Silent<String> silent = Silent.wrap("");
        Silent<Character> _ = silent.bind(s -> s.charAt(2));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSilentIndexOutOfBounds() {
        char _ = "".charAt(2);
    }

    @Test
    public void testSilentSilencesException() {
        Silent<Method> toString = Silent.wrap(String.class).bind(c -> c.getDeclaredMethod("toString"));
        Silent<Object> hello = toString.bind(m -> m.invoke("hello"));
        Object o = hello.get();
        assertEquals("hello", o);
    }

}