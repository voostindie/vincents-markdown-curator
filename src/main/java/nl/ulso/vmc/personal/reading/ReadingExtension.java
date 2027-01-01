package nl.ulso.vmc.personal.reading;

import dagger.BindsInstance;
import dagger.Subcomponent;
import nl.ulso.curator.extension.Extension;
import nl.ulso.curator.extension.ExtensionModule;
import nl.ulso.curator.extension.ExtensionScope;
import nl.ulso.dictionary.Dictionary;

/// Books, their authors and reading sessions, as an extension that is loaded at runtime.
@ExtensionScope
@Subcomponent(modules = {ExtensionModule.class, ReadingModule.class})
public interface ReadingExtension
    extends Extension
{
    @Subcomponent.Factory
    interface Factory
    {
        ReadingExtension create(@BindsInstance Dictionary configuration);
    }
}
