package nl.ulso.vmc.tweevv.trainers;

import jakarta.inject.Inject;
import nl.ulso.curator.extension.Extension;
import nl.ulso.curator.extension.ExtensionContext;
import nl.ulso.curator.extension.ExtensionFactory;
import nl.ulso.dictionary.Dictionary;

import java.util.Map;

import static java.util.Map.entry;

/// Creates the trainers extension from its configuration. All settings are optional:
///
/// ```yaml
/// extensions:
///   trainers:
///     compensations-folder: Trainersvergoedingen
///     seasons-folder: Seizoenen
///     tariff-groups-folder: Tariefgroepen
///     training-groups-folder: Trainingsgroepen
///     qualifications-folder: Kwalificatietoeslagen
///     contacts-folder: Contacten
///     tariffs-section: Tarieven
///     practices-section: Trainingen
///     activities-section: Taken
///     qualifications-section: Kwalificaties
///     personal-data-section: Persoonsgegevens
/// ```
///
/// The folders for seasons, tariff groups, training groups and qualifications are subfolders of the
/// compensations folder.
final class TrainersExtensionFactory
    implements ExtensionFactory
{
    static final String COMPENSATIONS_FOLDER = "compensations-folder";
    static final String SEASONS_FOLDER = "seasons-folder";
    static final String TARIFF_GROUPS_FOLDER = "tariff-groups-folder";
    static final String TRAINING_GROUPS_FOLDER = "training-groups-folder";
    static final String QUALIFICATIONS_FOLDER = "qualifications-folder";
    static final String CONTACTS_FOLDER = "contacts-folder";
    static final String TARIFFS_SECTION = "tariffs-section";
    static final String PRACTICES_SECTION = "practices-section";
    static final String ACTIVITIES_SECTION = "activities-section";
    static final String QUALIFICATIONS_SECTION = "qualifications-section";
    static final String PERSONAL_DATA_SECTION = "personal-data-section";

    private final TrainersExtension.Factory factory;

    @Inject
    TrainersExtensionFactory(TrainersExtension.Factory factory)
    {
        this.factory = factory;
    }

    @Override
    public String description()
    {
        return "Trainers, their qualifications and compensations per season, with queries to list " +
               "them.";
    }

    @Override
    public Map<String, String> supportedConfiguration()
    {
        return Map.ofEntries(
            entry(COMPENSATIONS_FOLDER,
                "Folder with everything on compensations, except for the trainers themselves; " +
                "defaults to `Trainersvergoedingen`."),
            entry(SEASONS_FOLDER,
                "Subfolder of the compensations folder with seasons; defaults to `Seizoenen`."),
            entry(TARIFF_GROUPS_FOLDER,
                "Subfolder of the compensations folder with tariff groups; defaults to " +
                "`Tariefgroepen`."),
            entry(TRAINING_GROUPS_FOLDER,
                "Subfolder of the compensations folder with training groups; defaults to " +
                "`Trainingsgroepen`."),
            entry(QUALIFICATIONS_FOLDER,
                "Subfolder of the compensations folder with qualifications; defaults to " +
                "`Kwalificatietoeslagen`."),
            entry(CONTACTS_FOLDER,
                "Folder with contacts, including trainers; defaults to `Contacten`."),
            entry(TARIFFS_SECTION,
                "Title of the section in a tariff group or qualification that lists amounts per " +
                "season; defaults to `Tarieven`."),
            entry(PRACTICES_SECTION,
                "Title of the section in a training group that lists the tariff group and " +
                "practices per season; defaults to `Trainingen`."),
            entry(ACTIVITIES_SECTION,
                "Title of the section in a contact that lists activities per season; defaults to " +
                "`Taken`."),
            entry(QUALIFICATIONS_SECTION,
                "Title of the section in a contact that lists qualifications per season; defaults " +
                "to `Kwalificaties`."),
            entry(PERSONAL_DATA_SECTION,
                "Title of the section in a contact that lists personal data; defaults to " +
                "`Persoonsgegevens`.")
        );
    }

    @Override
    public Extension create(Dictionary configuration, ExtensionContext context)
    {
        return factory.create(configuration);
    }
}
