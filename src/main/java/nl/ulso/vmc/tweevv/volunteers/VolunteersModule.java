package nl.ulso.vmc.tweevv.volunteers;

import dagger.Binds;
import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoSet;
import nl.ulso.curator.change.ChangeProcessor;
import nl.ulso.curator.extension.ExtensionBinding;
import nl.ulso.curator.extension.ExtensionScope;
import nl.ulso.curator.query.Query;
import nl.ulso.curator.statistics.MeasurementTracker;
import nl.ulso.dictionary.Dictionary;

/// Bindings of the volunteers extension; see [VolunteersExtension].
///
/// All change processors, queries and trackers are qualified with [ExtensionBinding] so that they
/// end up in the extension, not in the curator that loads it.
@Module
abstract class VolunteersModule
{
    @Provides
    @ExtensionScope
    static VolunteersSettings provideVolunteersSettings(Dictionary configuration)
    {
        return VolunteersSettings.from(configuration);
    }

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract Query bindVolunteersQuery(VolunteersQuery volunteersQuery);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract Query bindRetiredVolunteersQuery(RetiredVolunteersQuery retiredVolunteersQuery);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract Query bindGroupQuery(GroupQuery groupQuery);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract ChangeProcessor bindContactProducer(ContactProducer producer);

    @Binds
    abstract ContactRepository bindContactRepository(DefaultContactRepository repository);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract ChangeProcessor bindContactProcessor(DefaultContactRepository processor);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract MeasurementTracker bindContactTracker(DefaultContactRepository tracker);
}
