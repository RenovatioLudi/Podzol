package gtnhqol.podzol.neoforge;

import gtnhqol.podzol.Podzol;
import gtnhqol.podzol.client.PodzolClient;
import gtnhqol.podzol.client.PodzolConfigScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
//#if >=26.1.2
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
//#else
import net.neoforged.neoforge.network.PacketDistributor;
//#endif

/** Client only: the noclip rule and the Mods list's Config button. */
@Mod(value = Podzol.MODID, dist = Dist.CLIENT)
public final class NeoForgeClient {

    public NeoForgeClient(ModContainer container) {
        PodzolClient.init();
        //#if >=26.1.2
        Podzol.sendWanted = wanted -> ClientPacketDistributor.sendToServer(wanted);
        //#else
        Podzol.sendWanted = wanted -> PacketDistributor.sendToServer(wanted);
        //#endif
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (mod, parent) -> new PodzolConfigScreen(parent));
    }
}
