package nl.ulso.vmc.tweevv;

import dagger.Module;
import dagger.Provides;
import jakarta.inject.Named;
import nl.ulso.curator.CuratorModule;
import nl.ulso.vmc.tweevv.trainers.TrainersExtensionModule;
import nl.ulso.vmc.tweevv.volunteers.VolunteersExtensionModule;

import java.nio.file.Path;

import static nl.ulso.curator.CuratorModule.CONFIGURATION_DOCUMENT_KEY;
import static nl.ulso.curator.CuratorModule.WATCH_DOCUMENT_KEY;
import static nl.ulso.curator.VaultPaths.pathInUserHome;

@Module(includes = {
    CuratorModule.class,
    TrainersExtensionModule.class,
    VolunteersExtensionModule.class
})
abstract class TweevvNotesCuratorModule
{
    @Provides
    static Path provideVaultPath()
    {
        return pathInUserHome("TweeVV", "Notes");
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
