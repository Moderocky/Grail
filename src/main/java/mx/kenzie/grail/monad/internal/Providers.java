package mx.kenzie.grail.monad.internal;

import mx.kenzie.grail.monad.*;

public final class Providers {
    public static final ProvidingBox.Single<Object> NOTHING = MonadProviderService.registerProviderFor(Nothing.class, new NothingProvider<>(new NothingHandler()))::getCast;
    public static final ProvidingBox.Single<Object> DEEP_NOTHING = MonadProviderService.registerProviderFor(Nothing.Deep.class, new NothingProvider<>(new NothingHandler.Deep()))::getCast;
    public static final ProvidingBox.Single<Object> JUST = () -> new JustProvider<>(new JustHandler());
    public static final ProvidingBox.Single<Object> DEEP_JUST = MonadProviderService.registerProviderFor(Just.Deep.class, new JustProvider<>(new JustHandler.Deep()))::getCast;
    public static final ProvidingBox.Single<Object> MAYBE = MonadProviderService.registerProviderFor(Maybe.class, new MaybeProvider<>())::getCast;
    public static final ProvidingBox.Single<Object> DEEP_MAYBE = MonadProviderService.registerProviderFor(Maybe.Deep.class, new MaybeProvider.Deep<>())::getCast;
    public static final ProvidingBox.Multiple<Object> MANY = MonadProviderService.registerProviderFor(Many.class, new ManyProvider<>(new ManyHandler()))::getCast;
    public static final SilentProvider.Boxed<Object> SILENT = MonadProviderService.registerProviderFor(Silent.class, new SilentProvider<>(new SilentHandler()))::getCast;

    static {
        MonadProviderService.registerProviderFor(Just.class, new MaybeProvider<>());
        MonadProviderService.registerProviderFor(Just.class, new MaybeProvider<>());
    }
}
