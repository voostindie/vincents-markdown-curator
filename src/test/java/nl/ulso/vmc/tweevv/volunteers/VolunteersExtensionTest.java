package nl.ulso.vmc.tweevv.volunteers;

import com.google.common.jimfs.Configuration;
import com.google.common.jimfs.Jimfs;
import dagger.Component;
import dagger.Module;
import dagger.Provides;
import jakarta.inject.Named;
import jakarta.inject.Singleton;
import nl.ulso.curator.Curator;
import nl.ulso.curator.CuratorModule;
import nl.ulso.curator.RunMode;
import nl.ulso.curator.change.Change;
import nl.ulso.curator.change.Changelog;
import nl.ulso.curator.vault.Document;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.WatchService;
import java.util.stream.Stream;

import static nl.ulso.curator.CuratorModule.CONFIGURATION_DOCUMENT_KEY;
import static nl.ulso.curator.change.Changelog.changelogFor;
import static nl.ulso.dictionary.Dictionary.emptyDictionary;
import static org.assertj.core.api.Assertions.assertThat;

/// Runs a complete curator on an in-memory vault, with the volunteers loaded as an extension, and
/// applies single changes to documents in that vault to the change processors in the extension.
class VolunteersExtensionTest
{
    private static final String GROUP_QUERY =
        "<!--query:group\nseason: 2026-2027\nformat: table\n-->\n<!--/query-->\n";

    private static final String JANE = "Contacten/Jane.md";
    private static final Season SEASON = new Season(2026);

    private static Path vaultPath;

    private final ContactProducer producer =
        new ContactProducer(VolunteersSettings.from(emptyDictionary()));
    private final DefaultContactRepository repository = new DefaultContactRepository();

    @BeforeEach
    void createVault()
        throws IOException
    {
        vaultPath = Jimfs.newFileSystem(Configuration.unix()).getPath("/vault");
        Files.createDirectory(vaultPath);
    }

    @AfterEach
    void closeFileSystem()
        throws IOException
    {
        vaultPath.getFileSystem().close();
    }

    @Test
    void extensionIsActiveWhenConfigured()
        throws IOException
    {
        configure("volunteers:");
        write("Status.md", "<!--query:configuration-->\n<!--/query-->\n");
        runCurator();
        assertThat(read("Status.md"))
            .contains("- 🟢 **volunteers**")
            .contains("- **group**", "- **volunteers**", "- **retiredvolunteers**");
    }

    @Test
    void volunteersAreListedWithTheirActivitiesInTheSeason()
        throws IOException
    {
        configure("volunteers:");
        write("Teams/Bestuur.md", "");
        write("Contacten/Jane.md", contact(
            "- 2026-2027: [[Bestuur]] (voorzitter)", "- 2026-2027: Vlaggen", "- 2025-2026: Bar"));
        write("Contacten/John.md", contact("- 2025-2026: [[Bestuur]]"));
        write("Overview.md", seasonQuery("volunteers"));
        runCurator();
        assertThat(read("Overview.md"))
            .contains("[[Jane]]", "Vlaggen, [[Bestuur]] (voorzitter)")
            .doesNotContain("[[John]]", "Bar");
    }

    @Test
    void retiredVolunteersWereActiveInThePriorSeasonOnly()
        throws IOException
    {
        configure("volunteers:");
        write("Contacten/Jane.md", contact("- 2026-2027: Bar", "- 2025-2026: Bar"));
        write("Contacten/John.md", contact("- 2025-2026: Vlaggen"));
        write("Contacten/Jack.md", contact("- 2024-2025: Bar"));
        write("Overview.md", seasonQuery("retiredvolunteers"));
        runCurator();
        assertThat(read("Overview.md"))
            .contains("[[John]]", "Vlaggen")
            .doesNotContain("[[Jane]]", "[[Jack]]");
    }

    @Test
    void groupQueryListsVolunteersOfTheCurrentDocument()
        throws IOException
    {
        configure("volunteers:");
        write("Teams/Bestuur.md", GROUP_QUERY);
        write("Contacten/Jane.md", contact("- 2026-2027: [[Bestuur]] (voorzitter)"));
        write("Contacten/John.md", contact("- 2026-2027: Bar"));
        runCurator();
        assertThat(read("Teams/Bestuur.md"))
            .contains("[[Jane]]", "(voorzitter)")
            .doesNotContain("[[John]]");
    }

    @Test
    void activitiesOutsideTheContactsFolderOrSectionAreIgnored()
        throws IOException
    {
        configure("volunteers:");
        write("Contacten/Jane.md", contact("- 2026-2027: Bar").replace("## Taken", "## Notities"));
        write("Archief/John.md", contact("- 2026-2027: Bar"));
        write("Overview.md", seasonQuery("volunteers"));
        runCurator();
        assertThat(read("Overview.md")).doesNotContain("[[Jane]]", "[[John]]");
    }

    @Test
    void foldersAndSectionAreConfigurable()
        throws IOException
    {
        configure("""
            volunteers:
                contacts-folder: People
                activities-section: Tasks""");
        write("Groups/Board.md", GROUP_QUERY);
        write("People/Jane.md",
            contact("- 2026-2027: [[Board]] (chair)").replace("## Taken", "## Tasks"));
        write("Contacten/Ignored.md", contact("- 2026-2027: [[Board]]"));
        runCurator();
        assertThat(read("Groups/Board.md"))
            .contains("[[Jane]]", "(chair)")
            .doesNotContain("[[Ignored]]");
    }

    @Test
    void seasonIsRequired()
        throws IOException
    {
        configure("volunteers:");
        write("Volunteers.md", "<!--query:volunteers-->\n<!--/query-->\n");
        write("Retired.md", "<!--query:retiredvolunteers-->\n<!--/query-->\n");
        runCurator();
        assertThat(read("Volunteers.md")).contains("Property 'season' is not specified");
        assertThat(read("Retired.md")).contains("Property 'season' is not specified");
    }

    @Test
    void volunteersAreNotListedWhenExtensionIsNotConfigured()
        throws IOException
    {
        configure("journal:");
        write("Contacten/Jane.md", contact("- 2026-2027: Bar"));
        write("Overview.md", seasonQuery("volunteers"));
        runCurator();
        assertThat(read("Overview.md")).doesNotContain("[[Jane]]");
    }

    @Test
    void createdContactIsAdded()
        throws IOException
    {
        write(JANE, contact("- 2026-2027: Bar"));
        var changelog = process(Change.create(document("Contacten", "Jane"), Document.class));
        assertThat(activeContacts()).containsExactly("Jane");
        assertQueriesImpacted(changelog, true);
    }

    @Test
    void updatedContactIsReplaced()
        throws IOException
    {
        write(JANE, contact("- 2026-2027: Bar", "- 2026-2027: Vlaggen"));
        var oldJane = document("Contacten", "Jane");
        process(Change.create(oldJane, Document.class));
        write(JANE, contact("- 2026-2027: Vlaggen", "- 2026-2027: Website"));
        var newJane = document("Contacten", "Jane");
        var changelog = process(Change.update(oldJane, newJane, Document.class));
        assertThat(repository.contacts().flatMap(contact -> contact.activitiesIn(SEASON)))
            .extracting(Activity::name)
            .containsExactly("Vlaggen", "Website");
        assertQueriesImpacted(changelog, true);
    }

    @Test
    void updatedContactWithoutActivitiesIsNoLongerActive()
        throws IOException
    {
        write(JANE, contact("- 2026-2027: Bar"));
        var oldJane = document("Contacten", "Jane");
        process(Change.create(oldJane, Document.class));
        write(JANE, "");
        process(Change.update(oldJane, document("Contacten", "Jane"), Document.class));
        assertThat(activeContacts()).isEmpty();
    }

    @Test
    void deletedContactIsRemovedAndOthersAreKept()
        throws IOException
    {
        write(JANE, contact("- 2026-2027: Bar"));
        write("Contacten/John.md", contact("- 2026-2027: Bar"));
        var jane = document("Contacten", "Jane");
        process(Change.create(jane, Document.class));
        process(Change.create(document("Contacten", "John"), Document.class));
        var changelog = process(Change.delete(jane, Document.class));
        assertThat(activeContacts()).containsExactly("John");
        assertQueriesImpacted(changelog, true);
    }

    @Test
    void changesToOtherDocumentsAreIgnored()
        throws IOException
    {
        write("Teams/Bestuur.md", contact("- 2026-2027: Bar"));
        var team = document("Teams", "Bestuur");
        assertQueriesImpacted(process(Change.create(team, Document.class)), false);
        assertQueriesImpacted(process(Change.update(team, team, Document.class)), false);
        assertQueriesImpacted(process(Change.delete(team, Document.class)), false);
        assertThat(repository.contacts()).isEmpty();
    }

    /// Runs a single change through the change processors, in the same order as the curator.
    private Changelog process(Change<?> change)
    {
        var changelog = producer.apply(changelogFor(change));
        repository.apply(changelog);
        return changelog;
    }

    private Stream<String> activeContacts()
    {
        return repository.contacts()
            .filter(contact -> contact.isActiveIn(SEASON))
            .map(Contact::name);
    }

    private void assertQueriesImpacted(Changelog changelog, boolean impacted)
    {
        assertThat(Stream.of(
            new GroupQuery(repository),
            new VolunteersQuery(repository),
            new RetiredVolunteersQuery(repository)
        )).allMatch(query -> query.isImpactedBy(changelog, null) == impacted);
    }

    /// Reads the current version of a document from the vault.
    private static Document document(String folder, String name)
    {
        return DaggerVolunteersExtensionTest_TestCurator.create().curator().vault()
            .folder(folder).orElseThrow()
            .document(name).orElseThrow();
    }

    private static String contact(String... activities)
    {
        return "## Taken\n\n" + String.join("\n", activities) + "\n";
    }

    private static String seasonQuery(String name)
    {
        return "<!--query:" + name + "\nseason: 2026-2027\n-->\n<!--/query-->\n";
    }

    private static void configure(String extension)
        throws IOException
    {
        write("CONFIG.md", "```yaml\nextensions:\n  " + extension + "\n```\n");
    }

    private static void runCurator()
    {
        DaggerVolunteersExtensionTest_TestCurator.create().curator().run(RunMode.ONCE);
    }

    private static String read(String path)
        throws IOException
    {
        return Files.readString(vaultPath.resolve(path));
    }

    private static void write(String path, String content)
        throws IOException
    {
        var file = vaultPath.resolve(path);
        Files.createDirectories(file.getParent());
        Files.writeString(file, content);
    }

    @Singleton
    @Component(modules = TestModule.class)
    interface TestCurator
    {
        Curator curator();
    }

    @Module(includes = {CuratorModule.class, VolunteersExtensionModule.class})
    abstract static class TestModule
    {
        @Provides
        static Path provideVaultPath()
        {
            return vaultPath;
        }

        @Provides
        static WatchService provideWatchService(Path vaultPath)
        {
            try
            {
                return vaultPath.getFileSystem().newWatchService();
            }
            catch (IOException e)
            {
                throw new UncheckedIOException("Cannot create watch service", e);
            }
        }

        @Provides
        @Named(CONFIGURATION_DOCUMENT_KEY)
        static String provideConfigurationDocument()
        {
            return "CONFIG";
        }
    }
}
