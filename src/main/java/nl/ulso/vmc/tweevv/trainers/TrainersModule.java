package nl.ulso.vmc.tweevv.trainers;

import dagger.Binds;
import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoSet;
import nl.ulso.curator.change.ChangeProcessor;
import nl.ulso.curator.extension.ExtensionBinding;
import nl.ulso.curator.extension.ExtensionScope;
import nl.ulso.curator.query.Query;
import nl.ulso.curator.statistics.MeasurementTracker;
import nl.ulso.dictionary.Dictionary;

/// Bindings of the trainers extension; see [TrainersExtension].
///
/// All change processors, queries and trackers are qualified with [ExtensionBinding] so that they
/// end up in the extension, not in the curator that loads it.
@Module
abstract class TrainersModule
{
    @Provides
    @ExtensionScope
    static TrainersSettings provideTrainersSettings(Dictionary configuration)
    {
        return TrainersSettings.from(configuration);
    }

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract ChangeProcessor bindTrainerDataProducer(TrainerDataProducer producer);

    @Binds
    abstract TrainerDataRepository bindTrainerDataRepository(
        DefaultTrainerDataRepository repository);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract ChangeProcessor bindTrainerDataProcessor(DefaultTrainerDataRepository processor);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract MeasurementTracker bindTrainerDataTracker(DefaultTrainerDataRepository tracker);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract ChangeProcessor bindTrainerFrontMatterProcessor(
        TrainerFrontMatterProcessor processor);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract Query bindQualificationQuery(QualificationQuery qualificationQuery);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract Query bindTariffGroupQuery(TariffGroupQuery tariffGroupQuery);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract Query bindTrainingGroupQuery(TrainingGroupQuery trainingGroupQuery);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract Query bindTrainerQuery(TrainerQuery trainerQuery);

    @Binds
    @IntoSet
    @ExtensionBinding
    abstract Query bindTrainerCsvQuery(TrainerCsvQuery trainerCsvQuery);
}
