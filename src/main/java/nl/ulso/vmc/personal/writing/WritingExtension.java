package nl.ulso.vmc.personal.writing;

import dagger.BindsInstance;
import dagger.Subcomponent;
import nl.ulso.curator.extension.Extension;
import nl.ulso.curator.extension.ExtensionModule;
import nl.ulso.curator.extension.ExtensionScope;
import nl.ulso.dictionary.Dictionary;

/// Articles, with the date of their latest change, as an extension that is loaded at runtime.
@ExtensionScope
@Subcomponent(modules = {ExtensionModule.class, WritingModule.class})
public interface WritingExtension
    extends Extension
{
    @Subcomponent.Factory
    interface Factory
    {
        WritingExtension create(@BindsInstance Dictionary configuration);
    }
}
