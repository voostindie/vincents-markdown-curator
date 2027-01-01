package nl.ulso.vmc.personal.writing;

import jakarta.inject.Inject;
import nl.ulso.curator.extension.Extension;
import nl.ulso.curator.extension.ExtensionContext;
import nl.ulso.curator.extension.ExtensionFactory;
import nl.ulso.dictionary.Dictionary;

import java.util.Map;

/// Creates the writing extension from its configuration. All settings are optional:
///
/// ```yaml
/// extensions:
///   writing:
///     articles-folder: Articles
///     changelog-section: Changelog
/// ```
final class WritingExtensionFactory
    implements ExtensionFactory
{
    static final String ARTICLES_FOLDER = "articles-folder";
    static final String CHANGELOG_SECTION = "changelog-section";

    private final WritingExtension.Factory factory;

    @Inject
    WritingExtensionFactory(WritingExtension.Factory factory)
    {
        this.factory = factory;
    }

    @Override
    public String description()
    {
        return "Articles, dated by their changelog, with a query to list them.";
    }

    @Override
    public Map<String, String> supportedConfiguration()
    {
        return Map.of(
            ARTICLES_FOLDER,
            "Folder with articles, including its subfolders; defaults to `Articles`.",
            CHANGELOG_SECTION,
            "Title of the section that lists dated changes; defaults to `Changelog`."
        );
    }

    @Override
    public Extension create(Dictionary configuration, ExtensionContext context)
    {
        return factory.create(configuration);
    }
}
