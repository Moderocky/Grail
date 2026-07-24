package mx.kenzie.grail.monad;

import mx.kenzie.grail.monad.exception.MonadError;
import mx.kenzie.grail.monad.internal.MonadCreator;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.*;

public class NothingTest {

    @BeforeClass
    public static void beforeClass() throws Exception {
        MonadCreator.$synthesisEnabled = false;
    }

    @Test
    public void on() {
        class Foo {

        }
        Foo on = Nothing.on(Foo.class).visit();
        assertNotNull(on);
        assertNotSame(Foo.class, on.getClass());
        assertTrue(on instanceof Nothing);

        class Bar extends Foo {
            int x() {
                return 1;
            }
        }

        Bar onBar = Nothing.on(Bar.class).visit();
        assertNotNull(onBar);
        assertNotSame(Bar.class, onBar.getClass());
        assertTrue(onBar instanceof Nothing);
        assertEquals(0, onBar.x());

        Bar nothing = null;
        //noinspection ConstantValue
        Bar test = Nothing.on(nothing).visit();
        assertNotNull(test);
        assertNotSame(Bar.class, test.getClass());
        assertEquals(0, test.x());
    }

    @Test
    public void finalMethods() {
        class Foo {
            final int x() {
                return 1;
            }
        }
        Foo on = Nothing.on(Foo.class).visit();
        assertTrue(on instanceof Nothing);
        assertEquals(1, on.x());

    }

    @Test(expected = MonadError.class)
    public void unsafeForAccess() {
        class Foo {
            Integer x() {
                return 1;
            }
        }
        Foo on = Nothing.deep(Foo.class).visit();
        assertTrue(on instanceof Nothing);
        assertEquals((Integer) 1, on.x());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void unsafeForExtension() {
        record Foo() {
        }
        Nothing<Foo> foo = Nothing.deep(Foo.class);
        assertNotNull(foo);
        assertFalse(foo.isSafeForVisitation());
        foo.visit();
    }

    @Test
    public void getMemberDeeply() {
        class Bar {
            final String name = "t";
        }
        class Foo {
            Bar bar() {
                return null;
            }
        }
        Foo foo = Nothing.deep((Foo) null).visit();
        assertTrue(foo instanceof Nothing);
        assertEquals("t", foo.bar().name);
    }

    @Test
    public void asMonadSelf() {
        class Bar {
            final String name = "t";
        }
        class Foo {
            Bar bar() {
                return null;
            }
        }
        Nothing<Foo> foo = Nothing.deep((Foo) null);
        assertNotNull(foo);
        Nothing<Bar> bar = foo.bind(Foo::bar);
        assertNotNull(bar);
        Nothing<String> bind = bar.bind(Bar::toString);
        assertNull(bind.get());
        assertEquals("t", bar.visit().name);
    }

    @Test
    public void deep() {
        class Baz {
            final String name = "t";
        }
        class Bar {
            Baz baz() {
                return null;
            }
        }
        class Foo {
            Bar bar() {
                return null;
            }
        }
        Foo i = null;
        Foo foo = Nothing.deep(i).visit();
        assertNotNull(foo);
        assertEquals("t", foo.bar().baz().name);
    }

    @Test
    public void onNull() {
        class Foo {
            int i = 1;
            final int j = 1;
        }
        Foo foo = Monad.nothing((Foo) null).visit();
        assertNotNull(foo);
        assertEquals(0, foo.i);
        assertEquals(1, foo.j);
    }

    @Test
    public void get() {
    }
}