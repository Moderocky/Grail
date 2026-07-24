package mx.kenzie.grail.monad;

import mx.kenzie.grail.monad.internal.MonadCreator;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.*;

public class MaybeTest {

    @BeforeClass
    public static void beforeClass() {
        MonadCreator.$synthesisEnabled = false;
    }

    @Test
    public void simple() {
        Maybe<String> hello = Monad.maybe("hello");
        assertTrue(hello.isPresent());
        assertFalse(hello.isSafeForVisitation());
        assertEquals("hello", hello.get());
        assertTrue(hello instanceof Just<String>);
    }

    @Test
    public void just() {
        class Foo {

        }
        class Bar {
            Foo getFoo() {
                return new Foo();
            }
        }

        Maybe<Bar> maybe = Monad.maybe(new Bar());
        assertTrue(maybe.isSafeForVisitation());
        Bar bar = maybe.visit();
        assertNotNull(bar);
        assertNotNull(bar.getFoo());
        Foo foo = bar.getFoo();
        assertNotNull(foo);
        assertSame(Foo.class, foo.getClass());

        Foo foo1 = maybe.bind(Bar::getFoo).get();
        assertNotNull(foo1);
        assertSame(Foo.class, foo1.getClass());
    }

    @Test
    public void deep() {
        class Foo {
            final int x = 1;
        }
        class Bar {
            Foo getFoo() {
                return null;
            }
        }
        class Baz {
            Bar getBar() {
                return null;
            }
        }
        Baz whoKnows = null;

        Maybe<Baz> maybe = Monad.deepMaybe(whoKnows);
        Baz baz = maybe.visit();
        assertEquals(1, baz.getBar().getFoo().x);
    }

}