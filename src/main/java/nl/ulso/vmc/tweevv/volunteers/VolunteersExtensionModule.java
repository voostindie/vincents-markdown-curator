package nl.ulso.vmc.tweevv.volunteers;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.IntoMap;
import dagger.multibindings.StringKey;
import nl.ulso.curator.extension.ExtensionFactory;

/// Makes the volunteers available as an extension named `volunteers`. Include this module in a
/// curator, and enable the extension in the configuration document.
///
/// @see VolunteersExtensionFactory
@Module(subcomponents = VolunteersExtension.class)
public abstract class VolunteersExtensionModule
{
    @Binds
    @IntoMap
    @StringKey("volunteers")
    abstract ExtensionFactory bindVolunteersExtensionFactory(
        VolunteersExtensionFactory factory);
}
