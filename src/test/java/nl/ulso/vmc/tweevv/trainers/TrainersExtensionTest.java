package nl.ulso.vmc.tweevv.trainers;

import com.google.common.jimfs.Configuration;
import com.google.common.jimfs.Jimfs;
import dagger.Component;
import dagger.Module;
import dagger.Provides;
import jakarta.inject.Named;
import jakarta.inject.Singleton;
import nl.ulso.curator.*;
import nl.ulso.curator.change.Change;
import nl.ulso.curator.change.Changelog;
import nl.ulso.curator.vault.Document;
import nl.ulso.curator.vault.Folder;
import nl.ulso.dictionary.MutableDictionary;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import static nl.ulso.curator.CuratorModule.CONFIGURATION_DOCUMENT_KEY;
import static nl.ulso.curator.change.Changelog.changelogFor;
import static nl.ulso.dictionary.Dictionary.emptyDictionary;
import static nl.ulso.dictionary.Dictionary.mutableDictionary;
import static org.assertj.core.api.Assertions.assertThat;

/// Runs a complete curator on an in-memory vault, with the trainers loaded as an extension, and
/// applies single changes to documents in that vault to the change processors in the extension.
class TrainersExtensionTest
{
    private static final String SEASON = "2026-2027";
    private static final String SEASONS = "Trainersvergoedingen/Seizoenen";
    private static final String TARIFF_GROUPS = "Trainersvergoedingen/Tariefgroepen";
    private static final String TRAINING_GROUPS = "Trainersvergoedingen/Trainingsgroepen";
    private static final String QUALIFICATIONS = "Trainersvergoedingen/Kwalificatietoeslagen";
    private static final String CONTACTS = "Contacten";

    private static final String JANE = """
        # Jane

        ## Persoonsgegevens

        - [[IBAN]]: NL01
        - [[E-mail]]: jane@example.com
        - [[VOG]]: 2025-09-01
        - [[Woonplaats]]: Utrecht
        - [[Coach]]

        ## Taken

        - [[2026-2027]]: [[Trainer]] [[DS1]] (50%)
        - [[2026-2027]]: [[Trainer]] [[MA1]]
        - [[2026-2027]]: [[Bestuur]] [[DS1]]
        - [[2026-2027]]: Bar

        ## Kwalificaties

        - [[2026-2027]]: [[VT 3]]
        - [[2026-2027]]: [[VT 2]]
        - [[2026-2027]]: geen
        """;
    private static final String JOHN = "## Taken\n\n- [[2026-2027]]: [[Trainer]] [[DS1]] (12,5%)\n";

    private static Path vaultPath;

    private final TrainerDataProducer producer =
        new TrainerDataProducer(TrainersSettings.from(emptyDictionary()));
    private final DefaultTrainerDataRepository repository = new DefaultTrainerDataRepository();
    private final Map<String, MutableDictionary> frontMatter = new HashMap<>();
    private final TrainerFrontMatterProcessor frontMatterProcessor =
        new TrainerFrontMatterProcessor(repository, (document, consumer) ->
            consumer.accept(
                frontMatter.computeIfAbsent(document.name(), _ -> mutableDictionary())));

    @BeforeEach
    void createVault()
        throws IOException
    {
        vaultPath = Jimfs.newFileSystem(Configuration.unix()).getPath("/vault");
        Files.createDirectory(vaultPath);
        write("CONFIG.md", "```yaml\nextensions:\n  trainers:\n```\n");
        write(SEASONS + "/2026-2027.md", "");
        write(TARIFF_GROUPS + "/Senioren.md", "## Tarieven\n\n- [[2026-2027]]: €250,50\n");
        write(TARIFF_GROUPS + "/Jeugd.md", "## Tarieven\n\n- [[2026-2027]]: € 100,-\n");
        write(TRAINING_GROUPS + "/DS1.md",
            "## Trainingen\n\n- [[2026-2027]]: [[Senioren]] 2 keer per week\n");
        write(TRAINING_GROUPS + "/MA1.md",
            "## Trainingen\n\n- [[2026-2027]]: [[Jeugd]] 3 keer per 2 weken\n");
        write(QUALIFICATIONS + "/VT 2.md", "## Tarieven\n\n- [[2026-2027]]: €50,-\n");
        write(QUALIFICATIONS + "/VT 3.md", "## Tarieven\n\n- [[2026-2027]]: €75,-\n");
        write(CONTACTS + "/Jane.md", JANE);
        write(CONTACTS + "/John.md", JOHN);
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
        assertThat(run("<!--query:configuration-->\n<!--/query-->\n"))
            .contains("- 🟢 **trainers**")
            .contains("- **trainers**", "- **trainerscsv**", "- **qualifications**",
                "- **tariffgroups**", "- **traininggroups**");
    }

    @Test
    void queriesAreUnknownWhenExtensionIsNotConfigured()
        throws IOException
    {
        write("CONFIG.md", "```yaml\nextensions:\n  journal:\n```\n");
        assertThat(run(query("trainers"))).doesNotContain("[[Jane]]");
        assertThat(read(CONTACTS + "/Jane.md")).isEqualTo(JANE);
    }

    @Test
    void trainersAreListedWithGroupsQualificationsAndCompensation()
        throws IOException
    {
        // Jane: 2 * 250.50 * 50% + 1.5 * 100 + 50 + 75; John: 2 * 250.50 * 12.5%
        assertThat(rows(run(query("trainers")))).containsExactly(
            "[[Jane]]|[[DS1]] (50%), [[MA1]]|[[VT 2]], [[VT 3]]|€ 525,50",
            "[[John]]|[[DS1]] (12,5%)||€ 62,62");
    }

    @Test
    void trainersAreListedAsCsv()
        throws IOException
    {
        assertThat(run(query("trainerscsv")).replace('\u00a0', ' ')).contains("""
            ```csv
            Trainer,E-mail,Woonplaats,IBAN,VOG,Onder 16,Coach,Teams,Kwalificaties,Vergoeding
            Jane,jane@example.com,Utrecht,NL01,2025-09-01,false,true,"DS1 (50%), MA1","VT 2, VT 3","€ 525,50"
            John,,,,,false,false,"DS1 (12,5%)",,"€ 62,62"
            ```
            """);
    }

    @Test
    void qualificationsAreListedWithTrainers()
        throws IOException
    {
        assertThat(rows(run(query("qualifications")))).containsExactly(
            "[[VT 2]]|€ 50,00|[[Jane]]",
            "[[VT 3]]|€ 75,00|[[Jane]]");
    }

    @Test
    void tariffGroupsAreListedWithTrainingGroups()
        throws IOException
    {
        assertThat(rows(run(query("tariffgroups")))).containsExactly(
            "[[Jeugd]]|€ 100,00|[[MA1]]",
            "[[Senioren]]|€ 250,50|[[DS1]]");
    }

    @Test
    void trainingGroupsAreListedWithTrainers()
        throws IOException
    {
        assertThat(rows(run(query("traininggroups")))).containsExactly(
            "[[DS1]]|[[Senioren]]|2|[[Jane]] (50%), [[John]] (12,5%)",
            "[[MA1]]|[[Jeugd]]|1,5|[[Jane]]");
    }

    @Test
    void seasonDefaultsToTheCurrentDocument()
        throws IOException
    {
        write(SEASONS + "/2026-2027.md", "<!--query:trainers-->\n<!--/query-->\n");
        runCurator();
        assertThat(read(SEASONS + "/2026-2027.md")).contains("[[Jane]]");
    }

    @Test
    void unknownSeasonIsAnError()
        throws IOException
    {
        write(SEASONS + "/Info.md", "");
        assertThat(run("<!--query:trainers\nseason: Info\n-->\n<!--/query-->\n"))
            .contains("No season found for 'Info'");
    }

    @Test
    void personalDataOfTrainersIsWrittenToFrontMatter()
        throws IOException
    {
        var jack = "## Persoonsgegevens\n\n- [[IBAN]]: NL02\n";
        write(CONTACTS + "/Jack.md", jack);
        runCurator();
        assertThat(read(CONTACTS + "/Jane.md")).contains("iban: NL01", "e-mail: jane@example.com",
            "woonplaats: Utrecht", "vog: 2025-09-01", "onder16: false", "coach: true",
            "assistant: false");
        assertThat(read(CONTACTS + "/John.md")).contains("iban: ''", "vog: ''", "coach: false");
        assertThat(read(CONTACTS + "/Jack.md")).isEqualTo(jack);
    }

    @Test
    void foldersAndSectionsAreConfigurable()
        throws IOException
    {
        write("CONFIG.md", """
            ```yaml
            extensions:
              trainers:
                compensations-folder: Compensations
                seasons-folder: Seasons
                tariff-groups-folder: Tariffs
                training-groups-folder: Groups
                qualifications-folder: Diplomas
                contacts-folder: People
                tariffs-section: Amounts
                practices-section: Practices
                activities-section: Tasks
                qualifications-section: Certificates
                personal-data-section: Personal
            ```
            """);
        write("Compensations/Seasons/2026-2027.md", "");
        write("Compensations/Tariffs/Adults.md", "## Amounts\n\n- [[2026-2027]]: €10,-\n");
        write("Compensations/Groups/A1.md",
            "## Practices\n\n- [[2026-2027]]: [[Adults]] 1 keer per week\n");
        write("Compensations/Diplomas/D1.md", "## Amounts\n\n- [[2026-2027]]: €5,-\n");
        write("People/Jill.md", "## Personal\n\n- [[IBAN]]: NL03\n\n## Tasks\n\n" +
                                "- [[2026-2027]]: [[Trainer]] [[A1]]\n\n" +
                                "## Certificates\n\n- [[2026-2027]]: [[D1]]\n");
        assertThat(rows(run(query("trainers"))))
            .containsExactly("[[Jill]]|[[A1]]|[[D1]]|€ 15,00");
        assertThat(read("People/Jill.md")).contains("iban: NL03");
    }

    @Test
    void linesThatDoNotMatchAreIgnored()
        throws IOException
    {
        write(TARIFF_GROUPS + "/Gratis.md", "## Tarieven\n\n- [[2026-2027]]: gratis\n");
        write(TRAINING_GROUPS + "/A.md", "## Trainingen\n\n- [[2026-2027]]: 2 keer per week\n");
        write(TRAINING_GROUPS + "/B.md",
            "## Trainingen\n\n- [[2026-2027]]: [[Jeugd]] 2 keer per 0 weken\n");
        write(TRAINING_GROUPS + "/C.md",
            "## Trainingen\n\n- [[2026-2027]]: [[Gratis]] 2 keer per week\n");
        write(TRAINING_GROUPS + "/D.md",
            "## Notities\n\n- [[2026-2027]]: [[Jeugd]] 2 keer per week\n");
        write(CONTACTS + "/Jack.md", "## Taken\n\n- [[2026-2027]]: [[Trainer]] [[C]]\n\n" +
                                     "## Kwalificaties\n\n- [[2026-2027]]: [[VT 9]]\n");
        loadAll();
        var season = repository.season(SEASON).orElseThrow();
        assertThat(season.tariffGroups()).extracting(TariffGroup::name)
            .containsExactlyInAnyOrder("Senioren", "Jeugd");
        assertThat(season.trainingGroups()).extracting(TrainingGroup::name)
            .containsExactlyInAnyOrder("DS1", "MA1");
        assertThat(trainers()).containsExactlyInAnyOrder("Jane", "John");
    }

    @Test
    void documentsInOtherFoldersAreIgnored()
        throws IOException
    {
        write("Root.md", JANE);
        write("Overig/Jane.md", JANE);
        write("Overig/Seizoenen/2026-2027.md", "");
        write("Contacten/Oud/Jane.md", JANE);
        write("Trainersvergoedingen/Info.md", JANE);
        write("Trainersvergoedingen/Overig/Jane.md", JANE);
        write("Archief/Trainersvergoedingen/Seizoenen/2026-2027.md", "");
        for (var path : new String[]{"Root.md", "Overig/Jane.md", "Overig/Seizoenen/2026-2027.md",
            "Contacten/Oud/Jane.md", "Trainersvergoedingen/Info.md",
            "Trainersvergoedingen/Overig/Jane.md",
            "Archief/Trainersvergoedingen/Seizoenen/2026-2027.md"})
        {
            var document = document(path);
            assertQueriesImpacted(process(Change.create(document, Document.class)), false);
            assertQueriesImpacted(process(Change.delete(document, Document.class)), false);
        }
        assertThat(repository.seasons()).isEmpty();
        assertThat(repository.contacts()).isEmpty();
    }

    @Test
    void updatedTariffChangesCompensation()
        throws IOException
    {
        loadAll();
        var changelog = update(TARIFF_GROUPS + "/Senioren.md",
            "## Tarieven\n\n- [[2026-2027]]: €400,-\n");
        assertQueriesImpacted(changelog, true);
        assertThat(trainer("John").computeCompensation()).isEqualByComparingTo("100");
    }

    @Test
    void deletedTrainingGroupRemovesItsAssignmentsAndTrainers()
        throws IOException
    {
        loadAll();
        process(Change.delete(document(TRAINING_GROUPS + "/DS1.md"), Document.class));
        assertThat(trainers()).containsExactly("Jane");
        assertThat(trainer("Jane").assignments())
            .extracting(assignment -> assignment.trainingGroup().name()).containsExactly("MA1");
        assertThat(frontMatter.get("Jane").isEmpty()).isFalse();
        assertThat(frontMatter.get("John").isEmpty()).isTrue();
    }

    @Test
    void deletedSeasonTurnsTrainersIntoContacts()
        throws IOException
    {
        loadAll();
        var season = document(SEASONS + "/2026-2027.md");
        process(Change.delete(season, Document.class));
        assertThat(repository.season(SEASON)).isEmpty();
        assertThat(frontMatter.values()).allMatch(MutableDictionary::isEmpty);
        process(Change.create(season, Document.class));
        assertThat(trainers()).containsExactlyInAnyOrder("Jane", "John");
        assertThat(frontMatter.get("Jane").string("iban", null)).isEqualTo("NL01");
    }

    @Test
    void updatedContactIsReplaced()
        throws IOException
    {
        loadAll();
        update(CONTACTS + "/Jane.md", JANE.replace("NL01", "NL09").replace("[[DS1]] (50%)", "-"));
        assertThat(frontMatter.get("Jane").string("iban", null)).isEqualTo("NL09");
        assertThat(trainer("Jane").assignments()).hasSize(1);
    }

    @Test
    void factorIsZeroForOtherTrainingGroups()
        throws IOException
    {
        loadAll();
        var ma1 = repository.season(SEASON).orElseThrow().trainingGroups()
            .filter(group -> group.name().equals("MA1")).findFirst().orElseThrow();
        assertThat(trainer("Jane").factorFor(ma1)).isEqualByComparingTo(BigDecimal.ONE);
        assertThat(trainer("John").factorFor(ma1)).isZero();
        assertThat(ma1.link()).isEqualTo("[[MA1]]");
    }

    private Stream<String> trainers()
    {
        return repository.season(SEASON).orElseThrow().trainers().map(Trainer::name);
    }

    private Trainer trainer(String name)
    {
        return repository.season(SEASON).orElseThrow().trainers()
            .filter(trainer -> trainer.name().equals(name)).findFirst().orElseThrow();
    }

    /// Creates all documents in the vault, one by one.
    private void loadAll()
        throws IOException
    {
        try (var paths = Files.walk(vaultPath))
        {
            paths.filter(Files::isRegularFile)
                .map(path -> document(vaultPath.relativize(path).toString()))
                .forEach(document -> process(Change.create(document, Document.class)));
        }
    }

    private Changelog update(String path, String content)
        throws IOException
    {
        var oldDocument = document(path);
        write(path, content);
        return process(Change.update(oldDocument, document(path), Document.class));
    }

    /// Runs a single change through the change processors, in the same order as the curator.
    private Changelog process(Change<?> change)
    {
        var changelog = producer.apply(changelogFor(change));
        frontMatterProcessor.apply(repository.apply(changelog));
        return changelog;
    }

    private void assertQueriesImpacted(Changelog changelog, boolean impacted)
    {
        assertThat(Stream.of(
            new TrainerQuery(repository),
            new TrainerCsvQuery(repository),
            new QualificationQuery(repository),
            new TariffGroupQuery(repository),
            new TrainingGroupQuery(repository)
        )).allMatch(query -> query.isImpactedBy(changelog, null) == impacted);
    }

    /// Reads the current version of a document from the vault.
    private static Document document(String path)
    {
        var parts = path.replace(".md", "").split("/");
        Folder folder =
            DaggerTrainersExtensionTest_TestCurator.create().curator().vault();
        for (int i = 0; i < parts.length - 1; i++)
        {
            folder = folder.folder(parts[i]).orElseThrow();
        }
        return folder.document(parts[parts.length - 1]).orElseThrow();
    }

    private static String query(String name)
    {
        return "<!--query:" + name + "\nseason: 2026-2027\n-->\n<!--/query-->\n";
    }

    /// @return the cells of all rows with content in the table, without the alignment.
    private static Stream<String> rows(String markdown)
    {
        return markdown.replace('\u00a0', ' ').lines()
            .filter(line -> line.startsWith("| [["))
            .map(line -> line.substring(1, line.lastIndexOf('|')).trim().replaceAll(" *\\| *", "|"));
    }

    private static String run(String overview)
        throws IOException
    {
        write("Overview.md", overview);
        runCurator();
        return read("Overview.md");
    }

    private static void runCurator()
    {
        DaggerTrainersExtensionTest_TestCurator.create().curator().run(RunMode.ONCE);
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

    @Module(includes = {CuratorModule.class, TrainersExtensionModule.class})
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
