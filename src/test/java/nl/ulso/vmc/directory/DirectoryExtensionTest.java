package nl.ulso.vmc.directory;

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
import nl.ulso.curator.addon.alfred.AlfredExtensionModule;
import nl.ulso.curator.addon.journal.JournalExtensionModule;
import nl.ulso.curator.addon.project.ProjectExtensionModule;
import nl.ulso.curator.addon.projectjournal.ProjectJournalExtensionModule;
import nl.ulso.vmc.bilateral.BilateralMeetingExtensionModule;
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

/// Runs a complete curator on an in-memory vault, with the directory - and others - loaded as
/// extensions.
class DirectoryExtensionTest
{
    private static final String QUERY = "<!--query:%s-->\n<!--/query-->\n";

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
    void directoryIsLoadedFromConfiguration()
        throws IOException
    {
        write("CONFIG.md", """
            ```yaml
            extensions:
              directory:
                teams-folder: Groups
            ```
            """);
        write("Groups/Team A.md", "");
        write("Contacts/Alice.md", "");
        write("Status.md", QUERY.formatted("configuration"));
        var curator = DaggerDirectoryExtensionTest_TestCurator.create().curator();
        curator.run(RunMode.ONCE);
        assertThat(curator.query("roles").description())
            .isNotEqualTo(curator.query("unknown").description());
        assertThat(Files.readString(vaultPath.resolve("Status.md")))
            .contains("- 🟢 **directory**");
    }

    @Test
    void directoryLoadsTogetherWithOtherExtensions()
        throws IOException
    {
        write("CONFIG.md", """
            ```yaml
            extensions:
              project:
              journal:
              projectjournal:
              alfred:
                projects-path: Projects
              bilateral:
              directory:
            ```
            """);
        write("Projects/Project.md", "");
        write("Journal/2026-11-07.md", "## Activities\n\n- [[Project]]\n");
        write("Status.md", QUERY.formatted("configuration"));
        var curator = DaggerDirectoryExtensionTest_TestCurator.create().curator();
        curator.run(RunMode.ONCE);
        var status = Files.readString(vaultPath.resolve("Status.md"));
        assertThat(status).doesNotContain("🔴");
        for (var extension : new String[]{
            "alfred", "bilateral", "directory", "journal", "project", "projectjournal"})
        {
            assertThat(status).contains("- 🟢 **" + extension + "**");
        }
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

    @Module(includes = {
        CuratorModule.class,
        ProjectExtensionModule.class,
        JournalExtensionModule.class,
        ProjectJournalExtensionModule.class,
        AlfredExtensionModule.class,
        BilateralMeetingExtensionModule.class,
        DirectoryExtensionModule.class
    })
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
