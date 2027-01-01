package nl.ulso.vmc.tweevv.trainers;

import nl.ulso.curator.vault.*;

import java.util.*;

import static nl.ulso.curator.vault.InternalLinkFinder.extractInternalLinkTargetNamesFrom;

/// An item in an unordered list that starts with a link, optionally followed by a colon and a
/// value, like `- [[2026-2027]]: €250,-` or `- [[Coach]]`.
///
/// @param name  name of the document that is linked to.
/// @param value text after the colon, if there is a colon.
record ListItem(String name, Optional<String> value)
{
    private static final String BULLET = "- ";
    private static final String SEPARATOR = ": ";

    static Optional<ListItem> fromLine(String line)
    {
        if (!line.startsWith(BULLET))
        {
            return Optional.empty();
        }
        var separator = line.indexOf(SEPARATOR);
        var hasValue = separator != -1;
        var links = extractInternalLinkTargetNamesFrom(
            line.substring(BULLET.length(), hasValue ? separator : line.length()));
        if (links.size() != 1)
        {
            return Optional.empty();
        }
        var value = hasValue ? line.substring(separator + SEPARATOR.length()).trim() : null;
        return Optional.of(new ListItem(links.iterator().next(), Optional.ofNullable(value)));
    }

    /// @return all list items directly in the level 2 sections with the given title, in order; lines
    /// that aren't list items are skipped.
    static List<ListItem> findAll(Document document, String sectionTitle)
    {
        var finder = new ListItemFinder(sectionTitle);
        document.accept(finder);
        return finder.items;
    }

    private static final class ListItemFinder
        extends BreadthFirstVaultVisitor
    {
        private final String sectionTitle;
        private final List<ListItem> items = new ArrayList<>();

        private ListItemFinder(String sectionTitle)
        {
            this.sectionTitle = sectionTitle;
        }

        @Override
        public void visit(TextBlock textBlock)
        {
            if (textBlock.parentSection().filter(this::isSelected).isPresent())
            {
                textBlock.markdown().trim().lines()
                    .map(ListItem::fromLine)
                    .flatMap(Optional::stream)
                    .forEach(items::add);
            }
        }

        private boolean isSelected(Section section)
        {
            return section.level() == 2 && section.sortableTitle().contentEquals(sectionTitle);
        }
    }
}
