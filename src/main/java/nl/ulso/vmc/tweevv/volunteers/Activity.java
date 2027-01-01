package nl.ulso.vmc.tweevv.volunteers;

import java.util.Optional;

/// Something a volunteer does in a season, like `[[Bestuur]] (voorzitter)`.
///
/// @param name        name of the activity: the target of the first link in the description, or the
///                    full description if it has no links.
/// @param description full description, in Markdown.
record Activity(Season season, String name, String description)
{
    private static final String BULLET = "- ";
    private static final String SEPARATOR = ": ";
    private static final String LINK_START = "[[";
    private static final String LINK_END = "]]";

    /// Parses a line of the format `- <season>: <description>`.
    static Optional<Activity> fromLine(String line)
    {
        var separator = line.indexOf(SEPARATOR);
        if (!line.startsWith(BULLET) || separator == -1)
        {
            return Optional.empty();
        }
        var description = line.substring(separator + SEPARATOR.length()).trim();
        return Season.fromString(line.substring(BULLET.length(), separator))
            .map(season -> new Activity(season, nameFrom(description), description));
    }

    private static String nameFrom(String description)
    {
        var start = description.indexOf(LINK_START);
        var end = description.indexOf(LINK_END, start + LINK_START.length());
        return start == -1 || end == -1
            ? description
            : description.substring(start + LINK_START.length(), end);
    }

    /// @return the description without the activity itself; what's left is the role, if any.
    String role()
    {
        return description.equals(name)
            ? ""
            : description.replace(LINK_START + name + LINK_END, "").trim();
    }
}
