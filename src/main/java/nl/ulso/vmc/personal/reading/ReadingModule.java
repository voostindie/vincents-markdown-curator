package nl.ulso.vmc.personal.reading;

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

/// Bindings of the reading extension; see [ReadingExtension].
///
/// All change processors, queries and trackers are qualified with [ExtensionBinding] so that they
/// end up in the extension, not in the curator that loads it.
@Module
abstract class ReadingModule
{
    @Provides
    @ExtensionScope
    static ReadingSettings provideReadingSettings(Dictionary configuration)
    {
        return ReadingSettings.from(configuration);
    }

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract ChangeProcessor bindBookProducer(BookProducer producer);

    @Binds
    abstract BookRepository bindBookRepository(DefaultBookRepository repository);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract ChangeProcessor bindBookProcessor(DefaultBookRepository processor);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract MeasurementTracker bindBookTracker(DefaultBookRepository tracker);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract ChangeProcessor bindBookFrontMatterProcessor(BookFrontMatterProcessor processor);

    @Binds
    abstract AuthorRepository bindAuthorRepository(DefaultAuthorRepository repository);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract ChangeProcessor bindAuthorProducer(AuthorProducer producer);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract ChangeProcessor bindAuthorProcessor(DefaultAuthorRepository processor);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract MeasurementTracker bindAuthorTracker(DefaultAuthorRepository tracker);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract ChangeProcessor bindBookAuthorProcessor(BookAuthorProcessor processor);

    @Binds
    abstract Library bindLibrary(DefaultLibrary library);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract Query bindBooksQuery(BooksQuery booksQuery);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract Query bindReadingQuery(ReadingQuery readingQuery);
}
