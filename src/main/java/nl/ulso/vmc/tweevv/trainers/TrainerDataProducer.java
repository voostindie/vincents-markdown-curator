package nl.ulso.vmc.tweevv.trainers;

import jakarta.inject.Inject;
import nl.ulso.curator.change.EntityTransformer;
import nl.ulso.curator.extension.ExtensionScope;
import nl.ulso.curator.vault.Document;
import nl.ulso.vmc.tweevv.trainers.TrainerData.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.regex.Pattern;

import static java.lang.Integer.parseInt;
import static nl.ulso.curator.vault.InternalLinkFinder.extractInternalLinkTargetNamesFrom;

/// Produces [TrainerData] from documents; the folder a document is in determines the kind of data.
///
/// All data is managed in normal Markdown files and sections with unordered lists. There's a little
/// work involved in pulling the data from these files, including matching regular expressions. Lines
/// that do not match are simply skipped.
@ExtensionScope
final class TrainerDataProducer
    extends EntityTransformer<Document, TrainerData>
{
    // Season: "2025-2026"
    private static final Pattern SEASON_PATTERN = Pattern.compile("\\d{4}-\\d{4}");
    // Amount: "€250,-", "€125,50", "€ 240,-"
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("€ ?(\\d+),(\\d{2}|-)");
    // Practice, option 1: "[[Tariff group]] 1 keer per week", "[[Tariff group]] 2 keer per week"
    // Practice, option 2: "[[Tariff group]] 3 keer per 2 weken"
    private static final Pattern PRACTICE_PATTERN = Pattern.compile(
        "(\\[\\[.*]]) (\\d+) keer per (?:week|([1-9]\\d*) weken)");
    // Trainer: "[[Trainer]] [[Training group]]", "[[Trainer]] [[Training group]] (50%)",
    // "[[Trainer]] [[Training group]] (12,50%)"
    private static final Pattern TRAINER_PATTERN = Pattern.compile(
        "(\\[\\[.*]]) (\\[\\[.*]])(?: \\((\\d+(?:,\\d{1,2})?)%\\))?");
    private static final String TRAINER_DOCUMENT = "Trainer";

    private final TrainersSettings settings;

    @Inject
    TrainerDataProducer(TrainersSettings settings)
    {
        this.settings = settings;
    }

    @Override
    protected Class<Document> sourceClass()
    {
        return Document.class;
    }

    @Override
    protected Class<TrainerData> targetClass()
    {
        return TrainerData.class;
    }

    @Override
    protected Optional<TrainerData> transform(Document document)
    {
        var folder = document.folder();
        if (folder.isRoot())
        {
            return Optional.empty();
        }
        var parent = folder.parent();
        if (parent.isRoot())
        {
            return folder.name().contentEquals(settings.contactsFolder())
                ? Optional.of(contactFrom(document))
                : Optional.empty();
        }
        if (parent.parent().isRoot()
            && parent.name().contentEquals(settings.compensationsFolder()))
        {
            return compensationDataFrom(document, folder.name());
        }
        return Optional.empty();
    }

    private Optional<TrainerData> compensationDataFrom(Document document, String folderName)
    {
        if (folderName.contentEquals(settings.seasonsFolder()))
        {
            return SEASON_PATTERN.matcher(document.name()).matches()
                ? Optional.of(new SeasonData(document))
                : Optional.empty();
        }
        if (folderName.contentEquals(settings.tariffGroupsFolder()))
        {
            return Optional.of(new TariffGroupData(document, amountsFrom(document)));
        }
        if (folderName.contentEquals(settings.qualificationsFolder()))
        {
            return Optional.of(new QualificationData(document, amountsFrom(document)));
        }
        if (folderName.contentEquals(settings.trainingGroupsFolder()))
        {
            return Optional.of(new TrainingGroupData(document,
                parse(document, settings.practicesSection(), this::parsePractice)));
        }
        return Optional.empty();
    }

    private TrainerData contactFrom(Document document)
    {
        return new ContactData(
            document,
            PersonalData.from(ListItem.findAll(document, settings.personalDataSection())),
            parse(document, settings.activitiesSection(), this::parseAssignment),
            parse(document, settings.qualificationsSection(), this::parseQualification)
        );
    }

    private List<Amount> amountsFrom(Document document)
    {
        return parse(document, settings.tariffsSection(), this::parseAmount);
    }

    /// Parses all items in a section that have a value; the name of each item is a season.
    private <T> List<T> parse(
        Document document, String section, BiFunction<String, String, Optional<T>> parser)
    {
        return ListItem.findAll(document, section).stream()
            .flatMap(item -> item.value()
                .flatMap(value -> parser.apply(item.name(), value))
                .stream())
            .toList();
    }

    private Optional<Amount> parseAmount(String season, String text)
    {
        var matcher = AMOUNT_PATTERN.matcher(text);
        if (!matcher.matches())
        {
            return Optional.empty();
        }
        // We know what we're parsing, so no need to catch runtime integer parse exceptions
        var euros = parseInt(matcher.group(1));
        var centString = matcher.group(2);
        var cents = centString.contentEquals("-") ? 0 : parseInt(centString);
        return Optional.of(new Amount(season, new BigDecimal(euros + ((double) cents) / 100)));
    }

    private Optional<Practice> parsePractice(String season, String text)
    {
        var matcher = PRACTICE_PATTERN.matcher(text);
        if (!matcher.matches())
        {
            return Optional.empty();
        }
        var count = parseInt(matcher.group(2));
        var weeks = matcher.group(3) == null ? 1 : parseInt(matcher.group(3));
        return Optional.of(new Practice(season, linkIn(matcher.group(1)),
            BigDecimal.valueOf(((double) count) / weeks)));
    }

    private Optional<ContactAssignment> parseAssignment(String season, String text)
    {
        var matcher = TRAINER_PATTERN.matcher(text);
        if (!matcher.matches() || !linkIn(matcher.group(1)).contentEquals(TRAINER_DOCUMENT))
        {
            return Optional.empty();
        }
        var percentageString = matcher.group(3);
        var percentage = percentageString != null
                         ? Double.parseDouble(percentageString.replace(',', '.'))
                         : 100.0;
        return Optional.of(new ContactAssignment(season, linkIn(matcher.group(2)),
            BigDecimal.valueOf(percentage / 100.0)));
    }

    private Optional<ContactQualification> parseQualification(String season, String text)
    {
        return extractInternalLinkTargetNamesFrom(text).stream()
            .findFirst()
            .map(qualification -> new ContactQualification(season, qualification));
    }

    /// @param text text that is known to contain a link.
    private static String linkIn(String text)
    {
        return extractInternalLinkTargetNamesFrom(text).iterator().next();
    }
}
