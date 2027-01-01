package nl.ulso.vmc.personal.reading;

import jakarta.inject.Inject;
import nl.ulso.curator.change.EntityTransformer;
import nl.ulso.curator.extension.ExtensionScope;
import nl.ulso.curator.vault.Document;

import java.util.Optional;

@ExtensionScope
final class AuthorProducer
    extends EntityTransformer<Document, Author>
{
    private final ReadingSettings settings;

    @Inject
    AuthorProducer(ReadingSettings settings)
    {
        this.settings = settings;
    }

    @Override
    protected Class<Document> sourceClass()
    {
        return Document.class;
    }

    @Override
    protected Class<Author> targetClass()
    {
        return Author.class;
    }

    @Override
    protected Optional<Author> transform(Document document)
    {
        if (!document.folder().isRoot()
            && document.folder().parent().isRoot()
            && document.folder().name().contentEquals(settings.authorsFolder()))
        {
            return Optional.of(new Author(document));
        }
        return Optional.empty();
    }
}
