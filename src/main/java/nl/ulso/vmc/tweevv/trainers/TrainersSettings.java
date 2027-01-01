package nl.ulso.vmc.tweevv.trainers;

import nl.ulso.dictionary.Dictionary;

import static nl.ulso.vmc.tweevv.trainers.TrainersExtensionFactory.*;

/// Settings of the trainers extension; see [TrainersExtensionFactory]. Package-private: the
/// extension receives its raw configuration, and [TrainersModule] turns it into settings.
record TrainersSettings(
    String compensationsFolder,
    String seasonsFolder,
    String tariffGroupsFolder,
    String trainingGroupsFolder,
    String qualificationsFolder,
    String contactsFolder,
    String tariffsSection,
    String practicesSection,
    String activitiesSection,
    String qualificationsSection,
    String personalDataSection)
{
    static TrainersSettings from(Dictionary configuration)
    {
        return new TrainersSettings(
            configuration.string(COMPENSATIONS_FOLDER, "Trainersvergoedingen"),
            configuration.string(SEASONS_FOLDER, "Seizoenen"),
            configuration.string(TARIFF_GROUPS_FOLDER, "Tariefgroepen"),
            configuration.string(TRAINING_GROUPS_FOLDER, "Trainingsgroepen"),
            configuration.string(QUALIFICATIONS_FOLDER, "Kwalificatietoeslagen"),
            configuration.string(CONTACTS_FOLDER, "Contacten"),
            configuration.string(TARIFFS_SECTION, "Tarieven"),
            configuration.string(PRACTICES_SECTION, "Trainingen"),
            configuration.string(ACTIVITIES_SECTION, "Taken"),
            configuration.string(QUALIFICATIONS_SECTION, "Kwalificaties"),
            configuration.string(PERSONAL_DATA_SECTION, "Persoonsgegevens")
        );
    }
}
