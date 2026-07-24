package mx.kenzie.grail.monad;

import mx.kenzie.grail.monad.internal.MonadCreator;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class ManyTest {

    @BeforeClass
    public static void beforeClass() {
        MonadCreator.$synthesisEnabled = false;
    }

    @Test
    public void simple() {
        Many<CharSequence> many = Many.of(List.of("abc", "xyz", "123"), CharSequence.class);
        CharSequence visit = many.visit();
        CharSequence sequence = visit.subSequence(1, 2);
        assertNotNull(sequence);
        assertTrue(sequence instanceof Many<?>);
        Many<CharSequence> converted = (Many<CharSequence>) sequence;
        List<CharSequence> list = converted.toList();
        assertEquals(List.of("b", "y", "2"), list);
    }

    @Test
    public void simple0() {
        List<CharSequence> abc = List.of("abc", "xyz", "123");
        Many<CharSequence> many = Many.of(abc);

        CharSequence visited = many.visit();
        CharSequence sequence = visited.subSequence(0, 2).subSequence(1, 2);
        Many<CharSequence> converted = (Many<CharSequence>) sequence;

        List<CharSequence> list = converted.toList();

        assertEquals(List.of("b", "y", "2"), list);
    }


}