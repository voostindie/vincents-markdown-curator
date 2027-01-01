package nl.ulso.vmc.personal.reading;

import nl.ulso.dictionary.Dictionary;

import static nl.ulso.vmc.personal.reading.ReadingExtensionFactory.*;

/// Settings of the reading extension; see [ReadingExtensionFactory]. Package-private: the extension
/// receives its raw configuration, and [ReadingModule] turns it into settings.
record ReadingSettings(
    String booksFolder,
    String authorsFolder,
    String authorsSection,
    String ratingSection,
    String sessionsSection)
{
    static ReadingSettings from(Dictionary configuration)
    {
        return new ReadingSettings(
            configuration.string(BOOKS_FOLDER, "Books"),
            configuration.string(AUTHORS_FOLDER, "Authors"),
            configuration.string(AUTHORS_SECTION, "Author"),
            configuration.string(RATING_SECTION, "Rating"),
            configuration.string(SESSIONS_SECTION, "Reading")
        );
    }
}
