package nl.ulso.vmc.tweevv.trainers;

import dagger.BindsInstance;
import dagger.Subcomponent;
import nl.ulso.curator.extension.Extension;
import nl.ulso.curator.extension.ExtensionModule;
import nl.ulso.curator.extension.ExtensionScope;
import nl.ulso.dictionary.Dictionary;

/// Trainers and their compensations per season, as an extension that is loaded at runtime.
@ExtensionScope
@Subcomponent(modules = {ExtensionModule.class, TrainersModule.class})
public interface TrainersExtension
    extends Extension
{
    @Subcomponent.Factory
    interface Factory
    {
        TrainersExtension create(@BindsInstance Dictionary configuration);
    }
}
