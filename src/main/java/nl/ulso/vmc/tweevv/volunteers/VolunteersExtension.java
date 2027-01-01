package nl.ulso.vmc.tweevv.volunteers;

import dagger.BindsInstance;
import dagger.Subcomponent;
import nl.ulso.curator.extension.Extension;
import nl.ulso.curator.extension.ExtensionModule;
import nl.ulso.curator.extension.ExtensionScope;
import nl.ulso.dictionary.Dictionary;

/// Volunteers and their activities per season, as an extension that is loaded at runtime.
@ExtensionScope
@Subcomponent(modules = {ExtensionModule.class, VolunteersModule.class})
public interface VolunteersExtension
    extends Extension
{
    @Subcomponent.Factory
    interface Factory
    {
        VolunteersExtension create(@BindsInstance Dictionary configuration);
    }
}
