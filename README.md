Grail
=====

### Opus #30

A toolkit with transformative functions.

## Monads

Monads are the core component of this library.
A [monad](https://en.wikipedia.org/wiki/Monad_(functional_programming)) is (loosely) a means of capturing a value and binding it in a computation.
E.g. _Java_'s `Optional<T>` is a monad capturing a `T` value and a piece of information (its 'null-ness' state).

Monads in Grail are more powerful: they can be treated as the captured element itself.
Several kinds of monad are supported in the library.

### Monad

The supertype `mx.kenzie.grail.monad.Monad` is the simplest version with no special properties.

A value is captured:
```java
Monad<Value> monad = () -> value;
```

A function transformation can be applied _in situ_:
```java
Monad<Other> other = monad.bind(Value::myMethod);
```

The captured value can be retrieved.
```java
Other output = other.get();
```

All other monad types extend this.

### Lazy

The `mx.kenzie.grail.monad.Lazy` 'lazy' monad evaluates all the functions in the binding chain only when the final value is obtained through `get`.

A value is captured:
```java
Monad<String> emptyString = Monad.lazy(String::new);
```

Transformations can be applied to the monad:
```java
Monad<String> altered = emptyString.bind(String::toUpperCase).bind(String::toLowerCase);
```

However, the methods are only called when the value is retrieved:
```java
String empty = altered.get(); // "".toUpperCase().toLowerCase();
```

### Nothing

The 'nothing' monad captures a `null` value.
This is useful for operating on null-values (or non-creatable types) as if they were real values.

```java
class Foo { int x = 1; int y = 2; }
Nothing<Foo> nothing = Monad.nothing((Foo) null);
```

Binding a function will not throw a null-pointer exception, but it will only create another 'nothing' monad.
```java
Nothing<String> notAString = nothing.bind(Foo::toString);
String isNull = notAString.get(); // null
```

#### Visitation

This monad type is _visitable_.
Visitable monads can be cast to their captured type and treated as such.

```java
class Foo { int x = 1; int y = 2; }
Nothing<Foo> nothing = Monad.nothing((Foo) null);
Foo not = nothing.visit();
```
This is equivalent to simply casting the value.

```java
Nothing<Foo> nothing = Monad.nothing((Foo) null);
Foo not = (Foo) nothing;
```

The visited value is **not** the same as the captured value: methods called on the visited value will reflect the captured value.
```java
Nothing<Foo> nothing = Monad.nothing((Foo) null);
Foo visited = (Foo) nothing; // not null
Foo got = nothing.get(); // null
```

Methods called on a visited `Nothing` monad will always return null, or a default value (0).
Non-constant fields will always return an empty value.

```java
class Foo { int x = 1; final int y = 2; }
Foo foo = Monad.nothing((Foo) null).visit();
// foo.x == 0 (non-constant)
// foo.y == 2 (constant)
```

Non-final method calls have no side effects.

### Nothing (Deep)

The 'nothing' monad has an alternative variation that will deeply-chain method calls.

```java
class Foo {
    Bar getBar() {return null;}
}

class Bar { int x = 1; }

Foo foo = Monad.deepNothing((Foo) null).visit();
Bar bar = foo.getBar(); // calling this creates another 'nothing'

int zero = bar.x;
```

### Just

The 'Just' monad operates on a non-null value.
This operates as a counterpart to `Nothing`.

```java
Just<Value> just = Just.on(Value.class, () -> value);
```

The `mx.kenzie.grail.monad.Just` 'just' monad should rarely be created by itself unless the user can assure the captured value is never null.

### Maybe

The 'Maybe' monad combines the `Nothing` and `Just` monads to create something like a _Java_ `Optional<T>`.

```java
Maybe<Value> maybe = Monad.maybe(value);
```

Like an optional, this can be tested for presence:
```java
boolean isPresent = maybe.isPresent();
```

However, the intended approach is to safely operate on the monad _whether or not_ the value is present.
A bound function will only be executed if the monad has captured a non-null value.

```java
Maybe<Value> maybe = Monad.maybe(value);
String string = maybe.bind(Value::toString).get();
// string might be null, but will not throw an exception
```

#### Visitation

This effect also applies to the visited monad.
Internally, a `Maybe` monad is always either a `Just` or a `Nothing`.

```java
import mx.kenzie.grail.monad.Monad;

Value maybe = Monad.maybe(value).visit();
// value is null but maybe is non-null
String string = maybe.toString();
// never throws an exception but string may be null
```

As with `Nothing`, a 'deep' `Maybe` type is also available.
This allows method calls to be chained.

## Type Safety & Final Values

Visitable monads extend the target class at runtime.

```java
class Foo { }
void main() {
    Foo foo = Monad.maybe((Foo) null);
    
    assert foo instanceof Foo;
    assert foo instanceof Monad<Foo>;
}
```

This object may behave in unexpected ways, and so should _never_ be shared outside the current scope.


Some types are never visitable, such as final classes like `String` or `Integer`.
These can still be wrapped as regular monads.




