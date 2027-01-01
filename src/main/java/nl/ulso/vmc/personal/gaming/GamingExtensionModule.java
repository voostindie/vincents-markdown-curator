package nl.ulso.vmc.personal.gaming;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.IntoMap;
import dagger.multibindings.StringKey;
import nl.ulso.curator.extension.ExtensionFactory;

/// Makes the games available as an extension named `gaming`. Include this module in a curator, and
/// enable the extension in the configuration document.
///
/// @see GamingExtensionFactory
@Module(subcomponents = GamingExtension.class)
public abstract class GamingExtensionModule
{
    @Binds
    @IntoMap
    @StringKey("gaming")
    abstract ExtensionFactory bindGamingExtensionFactory(GamingExtensionFactory factory);
}
