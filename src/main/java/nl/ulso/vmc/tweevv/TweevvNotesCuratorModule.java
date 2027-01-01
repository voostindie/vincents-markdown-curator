package nl.ulso.vmc.tweevv;

import dagger.*;
import dagger.Module;
import dagger.multibindings.IntoSet;
import jakarta.inject.Named;
import nl.ulso.curator.CuratorModule;
import nl.ulso.curator.change.ChangeProcessor;
import nl.ulso.curator.query.Query;
import nl.ulso.vmc.tweevv.trainers.*;
import nl.ulso.vmc.tweevv.volunteers.VolunteersExtensionModule;

import java.nio.file.Path;

import static nl.ulso.curator.CuratorModule.CONFIGURATION_DOCUMENT_KEY;
import static nl.ulso.curator.CuratorModule.WATCH_DOCUMENT_KEY;
import static nl.ulso.curator.VaultPaths.pathInUserHome;

@Module(includes = {
    CuratorModule.class,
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

    @Binds
    @IntoSet
    abstract ChangeProcessor bindTrainerModel(TrainerModel trainerModel);

    @Binds
    @IntoSet
    abstract Query bindQualificationQuery(QualificationQuery qualificationQuery);

    @Binds
    @IntoSet
    abstract Query bindTariffGroupQuery(TariffGroupQuery tariffGroupQuery);

    @Binds
    @IntoSet
    abstract Query bindTrainingGroupQuery(TrainingGroupQuery trainingGroupQuery);

    @Binds
    @IntoSet
    abstract Query bindTrainerQuery(TrainerQuery trainerQuery);

    @Binds
    @IntoSet
    abstract Query bindTrainerCsvQuery(TrainerCsvQuery trainerCsvQuery);
}
