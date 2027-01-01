package nl.ulso.vmc.tweevv.volunteers;

import nl.ulso.curator.vault.Document;

import java.util.Set;
import java.util.stream.Stream;

import static java.util.Comparator.comparing;

/// A contact, with all activities they volunteer for, across all seasons.
record Contact(Document document, Set<Activity> activities)
{
    Contact
    {
        activities = Set.copyOf(activities);
    }

    String name()
    {
        return document.name();
    }

    String link()
    {
        return document.link();
    }

    boolean isActiveIn(Season season)
    {
        return activitiesIn(season).findAny().isPresent();
    }

    /// @return the activities in the season, ordered by description.
    Stream<Activity> activitiesIn(Season season)
    {
        return activities.stream()
            .filter(activity -> activity.season().equals(season))
            .sorted(comparing(Activity::description));
    }

    @Override
    public String toString()
    {
        return name();
    }
}
