package gtnhqol.podzol.neoforge;

import gtnhqol.podzol.Packets;
import gtnhqol.podzol.Podzol;
import gtnhqol.podzol.PodzolConfig;
import gtnhqol.podzol.client.PodzolClient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** The entry point on both sides: the config and the one packet, which is optional on both ends. */
@Mod(Podzol.MODID)
public final class NeoForgeEntry {

    public NeoForgeEntry(IEventBus modBus) {
        PodzolConfig.load(FMLPaths.CONFIGDIR.get());
        //#if >=26.1.2
        Podzol.hasClientMod = player -> player.connection.hasChannel(Packets.Settings.TYPE);
        Podzol.cloneStack = (state, level, pos, includeData, player) ->
                state.getCloneItemStack(pos, level, includeData, player);
        //#else
        Podzol.hasClientMod = player -> player.connection.hasChannel(Packets.Settings.TYPE.id());
        //#endif
        Podzol.sendSettings = (player, settings) -> PacketDistributor.sendToPlayer(player, settings);
        modBus.addListener((RegisterPayloadHandlersEvent event) -> event.registrar("1").optional().playToClient(
                Packets.Settings.TYPE, Packets.Settings.CODEC,
                // only runs on a client, so a server never loads PodzolClient
                (payload, context) -> PodzolClient.accept(payload)));
    }
}
