package nl.ulso.vmc.tweevv.volunteers;

import nl.ulso.dictionary.Dictionary;

import static nl.ulso.vmc.tweevv.volunteers.VolunteersExtensionFactory.ACTIVITIES_SECTION;
import static nl.ulso.vmc.tweevv.volunteers.VolunteersExtensionFactory.CONTACTS_FOLDER;

/// Settings of the volunteers extension; see [VolunteersExtensionFactory]. Package-private: the
/// extension receives its raw configuration, and [VolunteersModule] turns it into settings.
record VolunteersSettings(String contactsFolder, String activitiesSection)
{
    static VolunteersSettings from(Dictionary configuration)
    {
        return new VolunteersSettings(
            configuration.string(CONTACTS_FOLDER, "Contacten"),
            configuration.string(ACTIVITIES_SECTION, "Taken")
        );
    }
}
