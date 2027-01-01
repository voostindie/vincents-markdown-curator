package nl.ulso.vmc.personal;

import dagger.*;
import dagger.Module;
import dagger.multibindings.IntoSet;
import jakarta.inject.Named;
import nl.ulso.curator.CuratorModule;
import nl.ulso.curator.query.Query;
import nl.ulso.vmc.personal.gaming.GamingExtensionModule;
import nl.ulso.vmc.personal.reading.ReadingExtensionModule;
import nl.ulso.vmc.personal.writing.WritingExtensionModule;

import java.nio.file.Path;

import static nl.ulso.curator.CuratorModule.CONFIGURATION_DOCUMENT_KEY;
import static nl.ulso.curator.CuratorModule.WATCH_DOCUMENT_KEY;
import static nl.ulso.curator.VaultPaths.pathInUserHome;

@Module(includes = {
    CuratorModule.class,
    WritingExtensionModule.class,
    ReadingExtensionModule.class,
    GamingExtensionModule.class
})
abstract class PersonalNotesCuratorModule
{
    @Provides
    static Path provideVaultPath()
    {
        return pathInUserHome("Personal", "Notes");
    }

    @Provides
    @Named(WATCH_DOCUMENT_KEY)
    static String watchDocument()
    {
        return "WATCHDOC";
    }

    /// The configuration document enables and configures the extensions.
    @Provides
    @Named(CONFIGURATION_DOCUMENT_KEY)
    static String configurationDocument()
    {
        return "CONFIG";
    }
}
