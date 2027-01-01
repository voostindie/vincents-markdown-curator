package nl.ulso.vmc.personal.gaming;

import jakarta.inject.Inject;
import nl.ulso.curator.extension.Extension;
import nl.ulso.curator.extension.ExtensionContext;
import nl.ulso.curator.extension.ExtensionFactory;
import nl.ulso.dictionary.Dictionary;

import java.util.Map;

/// Creates the gaming extension from its configuration. All settings are optional:
///
/// ```yaml
/// extensions:
///   gaming:
///     games-folder: Games
///     rating-section: Rating
/// ```
final class GamingExtensionFactory
    implements ExtensionFactory
{
    static final String GAMES_FOLDER = "games-folder";
    static final String RATING_SECTION = "rating-section";

    private final GamingExtension.Factory factory;

    @Inject
    GamingExtensionFactory(GamingExtension.Factory factory)
    {
        this.factory = factory;
    }

    @Override
    public String description()
    {
        return "Adds the cover and rating of games to their front matter.";
    }

    @Override
    public Map<String, String> supportedConfiguration()
    {
        return Map.of(
            GAMES_FOLDER, "Folder with games; defaults to `Games`.",
            RATING_SECTION, "Section in documents that holds the rating; defaults to `Rating`."
        );
    }

    @Override
    public Extension create(Dictionary configuration, ExtensionContext context)
    {
        return factory.create(configuration);
    }
}
