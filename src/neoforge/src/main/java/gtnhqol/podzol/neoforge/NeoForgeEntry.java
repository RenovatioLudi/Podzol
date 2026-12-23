package gtnhqol.podzol.neoforge;

import gtnhqol.podzol.Noclip;
import gtnhqol.podzol.Packets;
import gtnhqol.podzol.Podzol;
import gtnhqol.podzol.PodzolConfig;
import gtnhqol.podzol.client.PodzolClient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.minecraft.server.level.ServerPlayer;

/** The entry point on both sides: the config and the packets, which are optional on both ends. */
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
        Podzol.sendNoclipper = (player, noclipper) -> PacketDistributor.sendToPlayer(player, noclipper);
        modBus.addListener((RegisterPayloadHandlersEvent event) -> {
            PayloadRegistrar registrar = event.registrar("1").optional();
            // the client handlers only run on a client, so a server never loads PodzolClient
            registrar.playToClient(Packets.Settings.TYPE, Packets.Settings.CODEC,
                    (payload, context) -> PodzolClient.accept(payload));
            registrar.playToClient(Packets.Noclipper.TYPE, Packets.Noclipper.CODEC,
                    (payload, context) -> PodzolClient.accept(payload));
            registrar.playToServer(Packets.Wanted.TYPE, Packets.Wanted.CODEC, (payload, context) -> {
                if (context.player() instanceof ServerPlayer player) Noclip.wanted(player, payload);
            });
        });
    }
}
