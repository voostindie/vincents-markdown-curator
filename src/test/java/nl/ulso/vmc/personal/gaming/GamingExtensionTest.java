package nl.ulso.vmc.personal.gaming;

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

/// Runs a complete curator on an in-memory vault, with the games loaded as an extension.
class GamingExtensionTest
{
    private static final String GAME = """
        ![[Cover.jpg]]

        Great game.

        ## Rating

        ★★★★☆ (4)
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
        configure("gaming:");
        write("Status.md", "<!--query:configuration-->\n<!--/query-->\n");
        runCurator();
        assertThat(read("Status.md")).contains("- 🟢 **gaming**");
    }

    @Test
    void coverAndRatingAreWrittenToFrontMatter()
        throws IOException
    {
        configure("gaming:");
        write("Games/Game.md", GAME);
        runCurator();
        assertThat(read("Games/Game.md"))
            .contains("cover: '[[Cover.jpg]]'")
            .contains("rating: 4")
            .endsWith(GAME);
    }

    @Test
    void gameWithoutCoverAndRatingIsLeftAlone()
        throws IOException
    {
        var content = "Just text.\n\n## Rating\n\nNone (yet)\n";
        configure("gaming:");
        write("Games/Game.md", content);
        runCurator();
        assertThat(read("Games/Game.md")).isEqualTo(content);
    }

    @Test
    void onlyDocumentsDirectlyInTheGamesFolderAreGames()
        throws IOException
    {
        configure("gaming:");
        write("Game.md", GAME);
        write("Games/Archive/Old Game.md", GAME);
        write("Books/Book.md", GAME);
        runCurator();
        assertThat(read("Game.md")).isEqualTo(GAME);
        assertThat(read("Games/Archive/Old Game.md")).isEqualTo(GAME);
        assertThat(read("Books/Book.md")).isEqualTo(GAME);
    }

    @Test
    void folderAndSectionAreConfigurable()
        throws IOException
    {
        var game = GAME.replace("## Rating", "## Score");
        configure("gaming:\n    games-folder: Play\n    rating-section: Score");
        write("Play/Game.md", game);
        write("Games/Ignored.md", GAME);
        runCurator();
        assertThat(read("Play/Game.md")).contains("rating: 4");
        assertThat(read("Games/Ignored.md")).isEqualTo(GAME);
    }

    @Test
    void gamesAreLeftAloneWhenExtensionIsNotConfigured()
        throws IOException
    {
        configure("journal:");
        write("Games/Game.md", GAME);
        runCurator();
        assertThat(read("Games/Game.md")).isEqualTo(GAME);
    }

    private static void configure(String extension)
        throws IOException
    {
        write("CONFIG.md", "```yaml\nextensions:\n  " + extension + "\n```\n");
    }

    private static void runCurator()
    {
        DaggerGamingExtensionTest_TestCurator.create().curator().run(RunMode.ONCE);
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

    @Module(includes = {CuratorModule.class, GamingExtensionModule.class})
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
