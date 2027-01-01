package nl.ulso.vmc.personal.writing;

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

/// Bindings of the writing extension; see [WritingExtension].
///
/// All change processors, queries and trackers are qualified with [ExtensionBinding] so that they
/// end up in the extension, not in the curator that loads it.
@Module
abstract class WritingModule
{
    @Provides
    @ExtensionScope
    static WritingSettings provideWritingSettings(Dictionary configuration)
    {
        return WritingSettings.from(configuration);
    }

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract ChangeProcessor bindArticleProducer(ArticleProducer producer);

    @Binds
    abstract ArticleRepository bindArticleRepository(DefaultArticleRepository repository);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract ChangeProcessor bindArticleProcessor(DefaultArticleRepository processor);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract MeasurementTracker bindArticleTracker(DefaultArticleRepository tracker);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract Query bindArticleQuery(ArticleQuery articleQuery);
}
