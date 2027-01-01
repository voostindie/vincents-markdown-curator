package nl.ulso.vmc.personal.reading;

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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.WatchService;

import static nl.ulso.curator.CuratorModule.CONFIGURATION_DOCUMENT_KEY;
import static org.assertj.core.api.Assertions.assertThat;

/// Runs a complete curator on an in-memory vault, with the reading package loaded as an extension.
class ReadingExtensionTest
{
    private static final String BOOK = """
        ![[Cover.jpg]]

        Great book.

        ## Authors

        - [[Jane Doe]]

        ## Rating

        ★★★★☆ (4)

        ## Reading dates

        - [[2026-12-20]] - [[2027-01-01]]
        """;

    private static Path vaultPath;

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
        configure("reading:");
        write("Status.md", "<!--query:configuration-->\n<!--/query-->\n");
        runCurator();
        assertThat(read("Status.md"))
            .contains("- 🟢 **reading**")
            .contains("- **books**")
            .contains("- **reading**:");
    }

    @Test
    void coverRatingAndAuthorsAreWrittenToFrontMatter()
        throws IOException
    {
        configure("reading:");
        write("Books/Book.md", BOOK);
        write("Authors/Jane Doe.md", "");
        runCurator();
        assertThat(read("Books/Book.md"))
            .contains("cover: '[[Cover.jpg]]'")
            .contains("rating: 4")
            .containsPattern("authors:\\s+- '\\[\\[Jane Doe]]'")
            .endsWith(BOOK);
    }

    @Test
    void authorsWithoutDocumentAreNotWrittenToFrontMatter()
        throws IOException
    {
        configure("reading:");
        write("Books/Book.md", BOOK);
        runCurator();
        assertThat(read("Books/Book.md")).contains("rating: 4").doesNotContain("authors:");
    }

    @Test
    void onlyDocumentsDirectlyInTheBooksFolderAreBooks()
        throws IOException
    {
        configure("reading:");
        write("Book.md", BOOK);
        write("Books/Archive/Old Book.md", BOOK);
        write("Games/Game.md", BOOK);
        runCurator();
        assertThat(read("Book.md")).isEqualTo(BOOK);
        assertThat(read("Books/Archive/Old Book.md")).isEqualTo(BOOK);
        assertThat(read("Games/Game.md")).isEqualTo(BOOK);
    }

    @Test
    void booksQueryListsBooksOfAuthor()
        throws IOException
    {
        configure("reading:");
        write("Books/B.md", BOOK);
        write("Books/A.md", BOOK);
        write("Books/C.md", BOOK.replace("Jane Doe", "John Doe"));
        write("Authors/Jane Doe.md", "<!--query:books-->\n<!--/query-->\n");
        runCurator();
        assertThat(read("Authors/Jane Doe.md"))
            .contains("- [[A]]\n- [[B]]")
            .doesNotContain("[[C]]");
    }

    @Test
    void readingQueryListsSessionsInYear()
        throws IOException
    {
        configure("reading:");
        write("Books/Book.md", BOOK);
        write("Authors/Jane Doe.md", "");
        write("2025.md", readingQuery(2025));
        write("2026.md", readingQuery(2026));
        write("2027.md", readingQuery(2027));
        runCurator();
        assertThat(read("2025.md")).doesNotContain("[[Book]]");
        assertThat(read("2026.md")).contains("[[Book]]", "[[Jane Doe]]", "★★★★");
        assertThat(read("2027.md")).contains("[[Book]]");
    }

    @Test
    void foldersAndSectionsAreConfigurable()
        throws IOException
    {
        configure("""
            reading:
                books-folder: Library
                authors-folder: Writers
                authors-section: Written by
                rating-section: Score
                sessions-section: Sessions""");
        write("Library/Book.md", BOOK
            .replace("## Authors", "## Written by")
            .replace("## Rating", "## Score")
            .replace("## Reading dates", "## Sessions"));
        write("Writers/Jane Doe.md", "");
        write("Books/Ignored.md", BOOK);
        write("2026.md", readingQuery(2026));
        runCurator();
        assertThat(read("2026.md"))
            .contains("[[Book]]", "[[Jane Doe]]", "★★★★")
            .doesNotContain("[[Ignored]]");
        assertThat(read("Books/Ignored.md")).isEqualTo(BOOK);
    }

    @Test
    void booksAreLeftAloneWhenExtensionIsNotConfigured()
        throws IOException
    {
        configure("journal:");
        write("Books/Book.md", BOOK);
        runCurator();
        assertThat(read("Books/Book.md")).isEqualTo(BOOK);
    }

    private static String readingQuery(int year)
    {
        return "<!--query:reading\nyear: " + year + "\n-->\n<!--/query-->\n";
    }

    private static void configure(String extension)
        throws IOException
    {
        write("CONFIG.md", "```yaml\nextensions:\n  " + extension + "\n```\n");
    }

    private static void runCurator()
    {
        DaggerReadingExtensionTest_TestCurator.create().curator().run(RunMode.ONCE);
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

    @Module(includes = {CuratorModule.class, ReadingExtensionModule.class})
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
