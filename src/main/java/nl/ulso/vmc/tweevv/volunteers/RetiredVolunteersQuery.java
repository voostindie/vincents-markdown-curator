package nl.ulso.vmc.tweevv.volunteers;

import jakarta.inject.Inject;
import nl.ulso.curator.change.Changelog;
import nl.ulso.curator.query.*;

import java.util.List;
import java.util.Map;

import static java.util.Comparator.comparing;
import static java.util.stream.Collectors.joining;
import static nl.ulso.curator.query.QueryResult.error;
import static nl.ulso.curator.query.QueryResult.table;

final class RetiredVolunteersQuery
    implements Query
{
    private final ContactRepository contactRepository;

    @Inject
    RetiredVolunteersQuery(ContactRepository contactRepository)
    {
        this.contactRepository = contactRepository;
    }

    @Override
    public String name()
    {
        return "retiredvolunteers";
    }

    @Override
    public String description()
    {
        return "Lists all volunteers that retired after the prior season.";
    }

    @Override
    public Map<String, String> supportedConfiguration()
    {
        return Map.of("season", "Season to list; e.g. '2025-2026'.");
    }

    @Override
    public boolean isImpactedBy(Changelog changelog, QueryDefinition definition)
    {
        return changelog.changesFor(Contact.class).findAny().isPresent();
    }

    @Override
    public QueryResult run(QueryDefinition definition)
    {
        var seasonString = definition.configuration().string("season", null);
        if (seasonString == null)
        {
            return error("Property 'season' is not specified");
        }
        var list = Season.fromString(seasonString).stream()
            .flatMap(season -> contactRepository.contacts()
                .filter(contact -> !contact.isActiveIn(season)
                               && contact.isActiveIn(season.previous()))
                .map(contact -> Map.of(
                    "Vrijwilliger", contact.link(),
                    "Taak voorgaand seizoen", contact.activitiesIn(season.previous())
                        .map(Activity::description)
                        .collect(joining(", "))
                )))
            .sorted(comparing(map -> map.get("Vrijwilliger")))
            .toList();
        return table(List.of("Vrijwilliger", "Taak voorgaand seizoen"), list);
    }
}
