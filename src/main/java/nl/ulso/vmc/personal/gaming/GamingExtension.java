package nl.ulso.vmc.personal.gaming;

import dagger.BindsInstance;
import dagger.Subcomponent;
import nl.ulso.curator.extension.Extension;
import nl.ulso.curator.extension.ExtensionModule;
import nl.ulso.curator.extension.ExtensionScope;
import nl.ulso.dictionary.Dictionary;

/// Games, with their covers and ratings, as an extension that is loaded at runtime.
@ExtensionScope
@Subcomponent(modules = {ExtensionModule.class, GamingModule.class})
public interface GamingExtension
    extends Extension
{
    @Subcomponent.Factory
    interface Factory
    {
        GamingExtension create(@BindsInstance Dictionary configuration);
    }
}
