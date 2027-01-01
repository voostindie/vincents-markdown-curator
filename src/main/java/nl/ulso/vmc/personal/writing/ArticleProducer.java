package nl.ulso.vmc.personal.writing;

import jakarta.inject.Inject;
import nl.ulso.curator.change.EntityTransformer;
import nl.ulso.curator.extension.ExtensionScope;
import nl.ulso.curator.vault.*;
import nl.ulso.date.LocalDates;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static java.util.Comparator.naturalOrder;
import static java.util.regex.Pattern.compile;

@ExtensionScope
final class ArticleProducer
    extends EntityTransformer<Document, Article>
{
    private static final Pattern CHANGELOG_ENTRY_PATTERN =
        compile("^- \\[\\[(\\d{4}-\\d{2}-\\d{2})]]: .*$");

    private final WritingSettings settings;

    @Inject
    ArticleProducer(WritingSettings settings)
    {
        this.settings = settings;
    }

    @Override
    protected Class<Document> sourceClass()
    {
        return Document.class;
    }

    @Override
    protected Class<Article> targetClass()
    {
        return Article.class;
    }

    @Override
    protected Optional<Article> transform(Document document)
    {
        if (!document.isInPath(settings.articlesFolder()))
        {
            return Optional.empty();
        }
        var dateFinder = new DateFinder(settings.changelogSection());
        document.accept(dateFinder);
        return Optional.of(new Article(document.title(), dateFinder.date));
    }

    private static class DateFinder
        extends BreadthFirstVaultVisitor
    {
        private final String changelogSection;
        @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
        private Optional<LocalDate> date = Optional.empty();

        private DateFinder(String changelogSection)
        {
            this.changelogSection = changelogSection;
        }

        @Override
        public void visit(Section section)
        {
            if (section.level() == 2
                && section.sortableTitle().contentEquals(changelogSection)
                && !section.fragments().isEmpty()
                && section.fragments().getFirst() instanceof TextBlock textBlock)
            {
                textBlock.accept(this);
            }
        }

        @Override
        public void visit(TextBlock textBlock)
        {
            this.date = textBlock.markdown().trim().lines()
                .map(CHANGELOG_ENTRY_PATTERN::matcher)
                .filter(Matcher::matches)
                .map(matcher -> matcher.group(1))
                .map(LocalDates::parseDateOrNull)
                .filter(Objects::nonNull)
                .max(naturalOrder());
        }

        @Override
        public String toString()
        {
            return ArticleRepository.class.getSimpleName();
        }
    }
}
