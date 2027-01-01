package nl.ulso.vmc.personal.gaming;

import dagger.Binds;
import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoSet;
import nl.ulso.curator.change.ChangeProcessor;
import nl.ulso.curator.extension.ExtensionBinding;
import nl.ulso.curator.extension.ExtensionScope;
import nl.ulso.curator.statistics.MeasurementTracker;
import nl.ulso.dictionary.Dictionary;

/// Bindings of the gaming extension; see [GamingExtension].
///
/// All change processors and trackers are qualified with [ExtensionBinding] so that they end up in
/// the extension, not in the curator that loads it.
@Module
abstract class GamingModule
{
    @Provides
    @ExtensionScope
    static GamingSettings provideGamingSettings(Dictionary configuration)
    {
        return GamingSettings.from(configuration);
    }

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract ChangeProcessor bindGameProducer(GameProducer producer);

    @Binds
    abstract GameRepository bindGameRepository(DefaultGameRepository repository);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract ChangeProcessor bindGameProcessor(DefaultGameRepository processor);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract MeasurementTracker bindGameTracker(DefaultGameRepository tracker);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract ChangeProcessor bindGameFrontMatterProcessor(GameFrontMatterProcessor processor);
}
