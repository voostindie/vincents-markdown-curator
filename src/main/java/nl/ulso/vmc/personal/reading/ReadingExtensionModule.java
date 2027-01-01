package nl.ulso.vmc.personal.reading;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.IntoMap;
import dagger.multibindings.StringKey;
import nl.ulso.curator.extension.ExtensionFactory;

/// Makes books and authors available as an extension named `reading`. Include this module in a curator, and
/// enable the extension in the configuration document.
///
/// @see ReadingExtensionFactory
@Module(subcomponents = ReadingExtension.class)
public abstract class ReadingExtensionModule
{
    @Binds
    @IntoMap
    @StringKey("reading")
    abstract ExtensionFactory bindReadingExtensionFactory(ReadingExtensionFactory factory);
}
