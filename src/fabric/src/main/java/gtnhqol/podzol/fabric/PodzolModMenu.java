package gtnhqol.podzol.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import gtnhqol.podzol.client.PodzolConfigScreen;

/** Mod Menu's Config button. Only Mod Menu loads this class. */
public final class PodzolModMenu implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return PodzolConfigScreen::new;
    }
}
