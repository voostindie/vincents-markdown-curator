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

final class VolunteersQuery
    implements Query
{
    private final ContactRepository contactRepository;

    @Inject
    VolunteersQuery(ContactRepository contactRepository)
    {
        this.contactRepository = contactRepository;
    }

    @Override
    public String name()
    {
        return "volunteers";
    }

    @Override
    public String description()
    {
        return "Lists all volunteers for a specific season.";
    }

    @Override
    public Map<String, String> supportedConfiguration()
    {
        return Map.of("season", "Season to list; e.g. '2021-2022'.");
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
                .filter(contact -> contact.isActiveIn(season))
                .map(contact -> Map.of(
                    "Vrijwilliger", contact.link(),
                    "Taak", contact.activitiesIn(season)
                        .map(Activity::description)
                        .collect(joining(", "))
                )))
            .sorted(comparing(map -> map.get("Vrijwilliger")))
            .toList();
        return table(List.of("Vrijwilliger", "Taak"), list);
    }
}
