package nl.ulso.vmc.personal.gaming;

import nl.ulso.dictionary.Dictionary;

import static nl.ulso.vmc.personal.gaming.GamingExtensionFactory.GAMES_FOLDER;
import static nl.ulso.vmc.personal.gaming.GamingExtensionFactory.RATING_SECTION;

/// Settings of the gaming extension; see [GamingExtensionFactory]. Package-private: the extension
/// receives its raw configuration, and [GamingModule] turns it into settings.
record GamingSettings(String gamesFolder, String ratingSection)
{
    static GamingSettings from(Dictionary configuration)
    {
        return new GamingSettings(
            configuration.string(GAMES_FOLDER, "Games"),
            configuration.string(RATING_SECTION, "Rating")
        );
    }
}
