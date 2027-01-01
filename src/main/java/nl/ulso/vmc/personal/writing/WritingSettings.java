package nl.ulso.vmc.personal.writing;

import nl.ulso.dictionary.Dictionary;

import static nl.ulso.vmc.personal.writing.WritingExtensionFactory.ARTICLES_FOLDER;
import static nl.ulso.vmc.personal.writing.WritingExtensionFactory.CHANGELOG_SECTION;

/// Settings of the writing extension; see [WritingExtensionFactory]. Package-private: the extension
/// receives its raw configuration, and [WritingModule] turns it into settings.
record WritingSettings(String articlesFolder, String changelogSection)
{
    static WritingSettings from(Dictionary configuration)
    {
        return new WritingSettings(
            configuration.string(ARTICLES_FOLDER, "Articles"),
            configuration.string(CHANGELOG_SECTION, "Changelog")
        );
    }
}
