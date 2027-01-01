package nl.ulso.vmc.tweevv.volunteers;

import jakarta.inject.Inject;
import nl.ulso.curator.change.EntityTransformer;
import nl.ulso.curator.extension.ExtensionScope;
import nl.ulso.curator.vault.*;

import java.util.*;

@ExtensionScope
final class ContactProducer
    extends EntityTransformer<Document, Contact>
{
    private final VolunteersSettings settings;

    @Inject
    ContactProducer(VolunteersSettings settings)
    {
        this.settings = settings;
    }

    @Override
    protected Class<Document> sourceClass()
    {
        return Document.class;
    }

    @Override
    protected Class<Contact> targetClass()
    {
        return Contact.class;
    }

    @Override
    protected Optional<Contact> transform(Document document)
    {
        if (!document.folder().isRoot()
            && document.folder().parent().isRoot()
            && document.folder().name().contentEquals(settings.contactsFolder()))
        {
            var finder = new ActivityFinder(settings.activitiesSection());
            document.accept(finder);
            return Optional.of(new Contact(document, finder.activities));
        }
        return Optional.empty();
    }

    private static final class ActivityFinder
        extends BreadthFirstVaultVisitor
    {
        private final String activitiesSection;
        private final Set<Activity> activities = new HashSet<>();
        private boolean inSection = false;

        private ActivityFinder(String activitiesSection)
        {
            this.activitiesSection = activitiesSection;
        }

        @Override
        public void visit(Section section)
        {
            if (section.level() == 2 && section.sortableTitle().contentEquals(activitiesSection))
            {
                inSection = true;
                super.visit(section);
                inSection = false;
            }
        }

        @Override
        public void visit(TextBlock textBlock)
        {
            if (inSection)
            {
                textBlock.markdown().trim().lines()
                    .map(Activity::fromLine)
                    .flatMap(Optional::stream)
                    .forEach(activities::add);
            }
        }
    }
}
