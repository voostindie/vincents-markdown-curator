package nl.ulso.vmc.tweevv.volunteers;

import jakarta.inject.Inject;
import nl.ulso.curator.extension.Extension;
import nl.ulso.curator.extension.ExtensionContext;
import nl.ulso.curator.extension.ExtensionFactory;
import nl.ulso.dictionary.Dictionary;

import java.util.Map;

/// Creates the volunteers extension from its configuration. All settings are optional:
///
/// ```yaml
/// extensions:
///   volunteers:
///     contacts-folder: Contacten
///     activities-section: Taken
/// ```
final class VolunteersExtensionFactory
    implements ExtensionFactory
{
    static final String CONTACTS_FOLDER = "contacts-folder";
    static final String ACTIVITIES_SECTION = "activities-section";

    private final VolunteersExtension.Factory factory;

    @Inject
    VolunteersExtensionFactory(VolunteersExtension.Factory factory)
    {
        this.factory = factory;
    }

    @Override
    public String description()
    {
        return "Volunteers and their activities per season, with queries to list them.";
    }

    @Override
    public Map<String, String> supportedConfiguration()
    {
        return Map.of(
            CONTACTS_FOLDER, "Folder with contacts; defaults to `Contacten`.",
            ACTIVITIES_SECTION,
            "Title of the section in a contact that lists activities per season; defaults to " +
            "`Taken`."
        );
    }

    @Override
    public Extension create(Dictionary configuration, ExtensionContext context)
    {
        return factory.create(configuration);
    }
}
