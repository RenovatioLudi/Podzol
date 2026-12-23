package gtnhqol.podzol.neoforge;

import gtnhqol.podzol.Podzol;
import gtnhqol.podzol.client.PodzolClient;
import gtnhqol.podzol.client.PodzolConfigScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Client only: the noclip rule and the Mods list's Config button. */
@Mod(value = Podzol.MODID, dist = Dist.CLIENT)
public final class NeoForgeClient {

    public NeoForgeClient(ModContainer container) {
        PodzolClient.init();
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (mod, parent) -> new PodzolConfigScreen(parent));
    }
}
