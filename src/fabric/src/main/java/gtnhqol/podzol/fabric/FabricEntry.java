package gtnhqol.podzol.fabric;

import gtnhqol.podzol.Packets;
import gtnhqol.podzol.Podzol;
import gtnhqol.podzol.PodzolConfig;
import net.fabricmc.api.ModInitializer;
//#if >=1.21.1
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
//#else
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
//#endif
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;

/** The entry point on both sides: the config and the one packet. */
public final class FabricEntry implements ModInitializer {

    @Override
    public void onInitialize() {
        PodzolConfig.load(FabricLoader.getInstance().getConfigDir());

        //#if >=26.1.2
        PayloadTypeRegistry.clientboundPlay().register(Packets.Settings.TYPE, Packets.Settings.CODEC);
        Podzol.cloneStack = (state, level, pos, includeData, player) -> state.getCloneItemStack(level, pos, includeData);
        //#elif >=1.21.1
        PayloadTypeRegistry.playS2C().register(Packets.Settings.TYPE, Packets.Settings.CODEC);
        //#endif

        //#if >=1.21.1
        Podzol.hasClientMod = player -> ServerPlayNetworking.canSend(player, Packets.Settings.TYPE);
        Podzol.sendSettings = (player, settings) -> ServerPlayNetworking.send(player, settings);
        //#else
        Podzol.hasClientMod = player -> ServerPlayNetworking.canSend(player, Packets.SETTINGS);
        Podzol.sendSettings = (player, settings) -> {
            FriendlyByteBuf buf = PacketByteBufs.create();
            settings.write(buf);
            ServerPlayNetworking.send(player, Packets.SETTINGS, buf);
        };
        //#endif
    }
}
