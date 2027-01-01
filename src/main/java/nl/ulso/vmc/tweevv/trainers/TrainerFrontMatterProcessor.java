package nl.ulso.vmc.tweevv.trainers;

import jakarta.inject.Inject;
import nl.ulso.curator.change.*;
import nl.ulso.curator.extension.ExtensionScope;
import nl.ulso.curator.main.FrontMatterCollector;
import nl.ulso.dictionary.MutableDictionary;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static nl.ulso.curator.change.Change.isPayloadType;
import static nl.ulso.curator.change.ChangeHandler.newChangeHandler;

/// Writes the season-independent personal data of trainers as front matter, for easy consumption in
/// Obsidian's Base core plugin, and other tools that can act on YAML front matter.
///
/// Whether a contact is a trainer depends on more than the contact alone: removing a season, for
/// example, can turn trainers into ordinary contacts. That's why any change to the repository leads
/// to an update of all contacts.
@ExtensionScope
final class TrainerFrontMatterProcessor
    extends ChangeProcessorTemplate
{
    private static final String IBAN_PROPERTY = "iban";
    private static final String EMAIL_PROPERTY = "e-mail";
    private static final String RESIDENCY_PROPERTY = "woonplaats";
    private static final String COC_PROPERTY = "vog";
    private static final String UNDER_16_PROPERTY = "onder16";
    private static final String COACH_PROPERTY = "coach";
    private static final String ASSISTANT_PROPERTY = "assistant";

    private final TrainerDataRepository repository;
    private final FrontMatterCollector frontMatterCollector;

    @Inject
    TrainerFrontMatterProcessor(
        TrainerDataRepository repository, FrontMatterCollector frontMatterCollector)
    {
        this.repository = repository;
        this.frontMatterCollector = frontMatterCollector;
    }

    @Override
    public Set<Class<?>> consumedPayloadTypes()
    {
        return Set.of(TrainerDataRepository.class);
    }

    @Override
    protected List<ChangeHandler> createChangeHandlers()
    {
        return List.of(newChangeHandler(
            isPayloadType(TrainerDataRepository.class), (_, _) -> updateAllContacts()));
    }

    private void updateAllContacts()
    {
        var seasons = repository.seasons();
        repository.contacts().forEach(contact ->
        {
            var document = contact.document();
            var isTrainer = seasons.stream()
                .anyMatch(season -> season.trainerFor(document).isPresent());
            frontMatterCollector.updateFrontMatterFor(document, dictionary ->
            {
                if (isTrainer)
                {
                    setProperties(dictionary, contact.personalData());
                }
                else
                {
                    removeProperties(dictionary);
                }
            });
        });
    }

    private void setProperties(MutableDictionary dictionary, PersonalData data)
    {
        dictionary.setProperty(IBAN_PROPERTY, data.iban().orElse(""));
        dictionary.setProperty(EMAIL_PROPERTY, data.email().orElse(""));
        dictionary.setProperty(RESIDENCY_PROPERTY, data.residency().orElse(""));
        dictionary.setProperty(COC_PROPERTY,
            data.certificateOfConductDate().map(LocalDate::toString).orElse(""));
        dictionary.setProperty(UNDER_16_PROPERTY, data.isUnder16());
        dictionary.setProperty(COACH_PROPERTY, data.isCoach());
        dictionary.setProperty(ASSISTANT_PROPERTY, data.isAssistant());
    }

    private void removeProperties(MutableDictionary dictionary)
    {
        dictionary.removeProperty(IBAN_PROPERTY);
        dictionary.removeProperty(EMAIL_PROPERTY);
        dictionary.removeProperty(RESIDENCY_PROPERTY);
        dictionary.removeProperty(COC_PROPERTY);
        dictionary.removeProperty(UNDER_16_PROPERTY);
        dictionary.removeProperty(COACH_PROPERTY);
        dictionary.removeProperty(ASSISTANT_PROPERTY);
    }
}
