package mx.kenzie.grail.monad;

import mx.kenzie.grail.monad.internal.MonadCreator;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.*;

public class MonadTest {

    @BeforeClass
    public static void beforeClass() {
        MonadCreator.$synthesisEnabled = false;
    }

    @Test
    public void noClassConstruction() {
        Monad<String> monad = () -> "Hello";
        CharSequence sequence = monad.bind(String::toUpperCase).bind(String::toLowerCase).bind(CharSequence.class::cast).get();
        assertNotNull(sequence);
        assertTrue(sequence instanceof String);
        assertEquals("hello", sequence);
    }

    @Test
    public void maybeVisit() {
        Monad<String> monad = () -> "Hello";
        CharSequence sequence = monad.bind(String::toUpperCase).bind(String::toLowerCase).bind(CharSequence.class::cast).maybeVisit();
        Monad<CharSequence> unvisited = Monad.unvisit(sequence);
        CharSequence chars = unvisited.get();
        assertEquals("hello", chars);
    }

    @Test
    public void justVisit() {
        Maybe<CharSequence> t = Just.deep(CharSequence.class, "t");
    }
}