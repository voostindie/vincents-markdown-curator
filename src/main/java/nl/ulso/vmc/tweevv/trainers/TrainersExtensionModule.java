package nl.ulso.vmc.tweevv.trainers;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.IntoMap;
import dagger.multibindings.StringKey;
import nl.ulso.curator.extension.ExtensionFactory;

/// Makes the trainers available as an extension named `trainers`. Include this module in a
/// curator, and enable the extension in the configuration document.
///
/// @see TrainersExtensionFactory
@Module(subcomponents = TrainersExtension.class)
public abstract class TrainersExtensionModule
{
    @Binds
    @IntoMap
    @StringKey("trainers")
    abstract ExtensionFactory bindTrainersExtensionFactory(TrainersExtensionFactory factory);
}
