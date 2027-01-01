package nl.ulso.vmc.personal.writing;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.IntoMap;
import dagger.multibindings.StringKey;
import nl.ulso.curator.extension.ExtensionFactory;

/// Makes the articles available as an extension named `writing`. Include this module in a
/// curator, and enable the extension in the configuration document.
///
/// @see WritingExtensionFactory
@Module(subcomponents = WritingExtension.class)
public abstract class WritingExtensionModule
{
    @Binds
    @IntoMap
    @StringKey("writing")
    abstract ExtensionFactory bindWritingExtensionFactory(WritingExtensionFactory factory);
}
