package nl.ulso.vmc.personal.gaming;

import jakarta.inject.Inject;
import nl.ulso.curator.change.EntityTransformer;
import nl.ulso.curator.extension.ExtensionScope;
import nl.ulso.curator.vault.*;

import java.util.Optional;

import static java.lang.Integer.parseInt;

@ExtensionScope
final class GameProducer
    extends EntityTransformer<Document, Game>
{
    private final GamingSettings settings;

    @Inject
    GameProducer(GamingSettings settings)
    {
        this.settings = settings;
    }

    @Override
    protected Class<Document> sourceClass()
    {
        return Document.class;
    }

    @Override
    protected Class<Game> targetClass()
    {
        return Game.class;
    }

    @Override
    protected Optional<Game> transform(Document document)
    {
        if (!document.folder().isRoot()
            && document.folder().parent().isRoot()
            && document.folder().name().contentEquals(settings.gamesFolder()))
        {
            var parser = new GameParser(settings.ratingSection());
            document.accept(parser);
            return Optional.of(parser.game);

        }
        return Optional.empty();
    }

    private static final class GameParser
        extends BreadthFirstVaultVisitor
    {
        private final String ratingSection;
        private String cover;
        private Integer rating;
        private Game game;

        private GameParser(String ratingSection)
        {
            this.ratingSection = ratingSection;
        }

        @Override
        public void visit(Document document)
        {
            game = null;
            rating = null;
            cover = null;
            super.visit(document);
            game = new Game(document, rating, cover);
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
                    if (section.title().startsWith(ratingSection))
                    {
                        extractRating(textBlock);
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
            cover = markdown.substring(start + 1, end + 2);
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
            try
            {
                rating = parseInt(content.substring(start + 1, end));
            }
            catch (NumberFormatException e)
            {
                // Nothing to do.
            }
        }
    }
}
