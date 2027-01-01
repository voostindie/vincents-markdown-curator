package nl.ulso.vmc.personal.reading;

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

import static java.lang.Integer.parseInt;
import static java.util.regex.Pattern.compile;

@ExtensionScope
final class BookProducer
    extends EntityTransformer<Document, Book>
{
    private final ReadingSettings settings;

    @Inject
    BookProducer(ReadingSettings settings)
    {
        this.settings = settings;
    }

    @Override
    protected Class<Document> sourceClass()
    {
        return Document.class;
    }

    @Override
    protected Class<Book> targetClass()
    {
        return Book.class;
    }

    @Override
    protected Optional<Book> transform(Document document)
    {
        if (!document.folder().isRoot()
            && document.folder().parent().isRoot()
            && document.folder().name().contentEquals(settings.booksFolder()))
        {
            var parser = new BookParser(settings);
            document.accept(parser);
            return Optional.of(parser.book);
        }
        return Optional.empty();
    }

    private static class BookParser
        extends BreadthFirstVaultVisitor
    {
        private static final Pattern DATE_PATTERN = compile("\\[\\[(\\d{4}-\\d{2}-\\d{2})]]");
        private final ReadingSettings settings;
        private MutableBook book;

        private BookParser(ReadingSettings settings)
        {
            this.settings = settings;
        }

        @Override
        public void visit(Document document)
        {
            book = new MutableBook(document);
            super.visit(document);
        }

        @Override
        public void visit(TextBlock textBlock)
        {
            textBlock.parentSection().ifPresentOrElse(section ->
                {
                    if (section.level() != 2)
                    {
                        return;
                    }
                    if (section.title().startsWith(settings.authorsSection()))
                    {
                        extractAuthors(textBlock);
                    }
                    if (section.title().startsWith(settings.ratingSection()))
                    {
                        extractRating(textBlock);
                    }
                    if (section.title().startsWith(settings.sessionsSection()))
                    {
                        extractSessions(textBlock);
                    }
                },
                () -> extractCover(textBlock)
            );
        }

        private void extractCover(TextBlock block)
        {
            var markdown = block.markdown();
            var start = markdown.indexOf("![[");
            if (start == -1)
            {
                return;
            }
            var end = markdown.indexOf("]]", start);
            if (end == -1)
            {
                return;
            }
            var cover = markdown.substring(start + 1, end + 2);
            book.setCover(cover);
        }

        private void extractAuthors(TextBlock block)
        {
            block.findInternalLinks().forEach(link ->
                book.addAuthor(link.targetDocument())
            );
        }

        private void extractRating(TextBlock block)
        {
            var content = block.markdown();
            var start = content.indexOf('(');
            if (start == -1)
            {
                return;
            }
            var end = content.indexOf(')', start + 1);
            if (end == -1)
            {
                return;
            }
            int rating;
            try
            {
                rating = parseInt(content.substring(start + 1, end));
            }
            catch (NumberFormatException e)
            {
                return;
            }
            book.setRating(rating);
        }

        private void extractSessions(TextBlock block)
        {
            block.markdown().lines()
                .filter(line -> line.startsWith("- [["))
                .map(DATE_PATTERN::matcher)
                .map(Matcher::results)
                .forEach(stream ->
                {
                    var dates = stream
                        .map(match -> match.group(1))
                        .limit(2)
                        .map(LocalDates::parseDateOrNull)
                        .filter(Objects::nonNull)
                        .toList();
                    if (dates.isEmpty())
                    {
                        return;
                    }
                    var start = dates.get(0);
                    LocalDate end = null;
                    if (dates.size() > 1)
                    {
                        end = dates.get(1);
                    }
                    book.addReadingSession(start, Optional.ofNullable(end));
                });
        }
    }
}
