package nl.ulso.vmc.personal.writing;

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

/// Runs a complete curator on an in-memory vault, with the articles loaded as an extension.
class WritingExtensionTest
{
    private static final String ARTICLE = """
        Great article.

        ## Changelog

        - [[2026-12-20]]: First version.
        - [[2027-01-01]]: Second version.
        - [[2026-12-25]]: Listed out of order.
        """;
    private static final String ARTICLES_QUERY = "<!--query:articles-->\n<!--/query-->\n";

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
        configure("writing:");
        write("Status.md", "<!--query:configuration-->\n<!--/query-->\n");
        runCurator();
        assertThat(read("Status.md"))
            .contains("- 🟢 **writing**")
            .contains("- **articles**");
    }

    @Test
    void articlesAreListedWithLatestChangeFirst()
        throws IOException
    {
        configure("writing:");
        write("Articles/Old.md", ARTICLE.replace("2027-01-01", "2026-12-21"));
        write("Articles/New.md", ARTICLE);
        write("Overview.md", ARTICLES_QUERY);
        runCurator();
        assertThat(read("Overview.md"))
            .containsSubsequence("[[2027-01-01]]", "[[New]]", "[[2026-12-25]]", "[[Old]]");
    }

    @Test
    void articlesWithoutChangelogAreListedLast()
        throws IOException
    {
        configure("writing:");
        write("Articles/Empty.md", "");
        write("Articles/Draft.md", "## Introduction\n\nJust text.\n");
        write("Articles/Published.md", ARTICLE);
        write("Overview.md", ARTICLES_QUERY);
        runCurator();
        assertThat(read("Overview.md"))
            .containsSubsequence("[[Published]]", "[[Draft]]")
            .containsSubsequence("[[Published]]", "[[Empty]]");
    }

    @Test
    void documentsInSubfoldersOfTheArticlesFolderAreArticles()
        throws IOException
    {
        configure("writing:");
        write("Articles/Archive/Archived.md", ARTICLE);
        write("Root.md", ARTICLE);
        write("Books/Book.md", ARTICLE);
        write("Overview.md", ARTICLES_QUERY);
        runCurator();
        assertThat(read("Overview.md"))
            .contains("[[Archived]]")
            .doesNotContain("[[Root]]", "[[Book]]");
    }

    @Test
    void folderAndSectionAreConfigurable()
        throws IOException
    {
        configure("writing:\n    articles-folder: Blog\n    changelog-section: History");
        write("Blog/Post.md", ARTICLE.replace("## Changelog", "## History"));
        write("Articles/Ignored.md", ARTICLE);
        write("Overview.md", ARTICLES_QUERY);
        runCurator();
        assertThat(read("Overview.md"))
            .contains("[[2027-01-01]]", "[[Post]]")
            .doesNotContain("[[Ignored]]");
    }

    @Test
    void articlesAreNotListedWhenExtensionIsNotConfigured()
        throws IOException
    {
        configure("journal:");
        write("Articles/Article.md", ARTICLE);
        write("Overview.md", ARTICLES_QUERY);
        runCurator();
        assertThat(read("Overview.md")).doesNotContain("[[Article]]");
    }

    private static void configure(String extension)
        throws IOException
    {
        write("CONFIG.md", "```yaml\nextensions:\n  " + extension + "\n```\n");
    }

    private static void runCurator()
    {
        DaggerWritingExtensionTest_TestCurator.create().curator().run(RunMode.ONCE);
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

    @Module(includes = {CuratorModule.class, WritingExtensionModule.class})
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
