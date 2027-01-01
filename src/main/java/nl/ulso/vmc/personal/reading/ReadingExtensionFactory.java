package nl.ulso.vmc.personal.reading;

import jakarta.inject.Inject;
import nl.ulso.curator.extension.Extension;
import nl.ulso.curator.extension.ExtensionContext;
import nl.ulso.curator.extension.ExtensionFactory;
import nl.ulso.dictionary.Dictionary;

import java.util.Map;

/// Creates the reading extension from its configuration. All settings are optional:
///
/// ```yaml
/// extensions:
///   reading:
///     books-folder: Books
///     authors-folder: Authors
///     authors-section: Author
///     rating-section: Rating
///     sessions-section: Reading
/// ```
///
/// Sections match on the start of their title: `Author` matches both "Author" and "Authors".
final class ReadingExtensionFactory
    implements ExtensionFactory
{
    static final String BOOKS_FOLDER = "books-folder";
    static final String AUTHORS_FOLDER = "authors-folder";
    static final String AUTHORS_SECTION = "authors-section";
    static final String RATING_SECTION = "rating-section";
    static final String SESSIONS_SECTION = "sessions-section";

    private final ReadingExtension.Factory factory;

    @Inject
    ReadingExtensionFactory(ReadingExtension.Factory factory)
    {
        this.factory = factory;
    }

    @Override
    public String description()
    {
        return "Books, their authors and reading sessions, with queries to list them.";
    }

    @Override
    public Map<String, String> supportedConfiguration()
    {
        return Map.of(
            BOOKS_FOLDER, "Folder with books; defaults to `Books`.",
            AUTHORS_FOLDER, "Folder with authors; defaults to `Authors`.",
            AUTHORS_SECTION,
            "Start of the title of the section that links to the authors; defaults to `Author`.",
            RATING_SECTION,
            "Start of the title of the section that holds the rating; defaults to `Rating`.",
            SESSIONS_SECTION,
            "Start of the title of the section that lists reading sessions; defaults to `Reading`."
        );
    }

    @Override
    public Extension create(Dictionary configuration, ExtensionContext context)
    {
        return factory.create(configuration);
    }
}
