package nl.ulso.vmc.tweevv.volunteers;

import jakarta.inject.Inject;
import nl.ulso.curator.change.Changelog;
import nl.ulso.curator.query.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.util.Comparator.comparing;
import static java.util.stream.Collectors.joining;
import static nl.ulso.curator.query.QueryResult.table;
import static nl.ulso.curator.query.QueryResult.unorderedList;

final class GroupQuery
    implements Query
{
    private final ContactRepository contactRepository;

    @Inject
    GroupQuery(ContactRepository contactRepository)
    {
        this.contactRepository = contactRepository;
    }

    @Override
    public String name()
    {
        return "group";
    }

    @Override
    public String description()
    {
        return "Lists all volunteers for an activity.";
    }

    @Override
    public Map<String, String> supportedConfiguration()
    {
        return Map.of(
            "season", "Season to list the people for; defaults to the current season",
            "name", "Name of the activity; defaults to the current document name",
            "format", "\"list\" or \"table\"; defaults to \"list\""
        );
    }

    @Override
    public boolean isImpactedBy(Changelog changelog, QueryDefinition definition)
    {
        return changelog.changesFor(Contact.class).findAny().isPresent();
    }

    @Override
    public QueryResult run(QueryDefinition definition)
    {
        var configuration = definition.configuration();
        var currentSeason = Season.forDate(LocalDate.now()).toString();
        var seasonString = configuration.string("season", currentSeason);
        var group = configuration.string("name", definition.document().name());
        var format = configuration.string("format", "list");
        var table = Season.fromString(seasonString).stream()
            .flatMap(season -> contactRepository.contacts()
                .flatMap(contact -> toRow(contact, season, group).stream()))
            .sorted(comparing(map -> map.get("Vrijwilliger")))
            .toList();
        if (format.contentEquals("table"))
        {
            return table(List.of("Vrijwilliger", "Rol"), table);
        }
        return unorderedList(table.stream().map(map -> map.get("Vrijwilliger")).toList());
    }

    private Optional<Map<String, String>> toRow(Contact contact, Season season, String group)
    {
        var activities = contact.activitiesIn(season)
            .filter(activity -> activity.name().equals(group))
            .toList();
        if (activities.isEmpty())
        {
            return Optional.empty();
        }
        return Optional.of(Map.of(
            "Vrijwilliger", contact.link(),
            "Rol", activities.stream().map(Activity::role).collect(joining(", "))
        ));
    }
}
