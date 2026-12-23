package gtnhqol.podzol.fabric;

import gtnhqol.podzol.Noclip;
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

/** The entry point on both sides: the config and the packets. */
public final class FabricEntry implements ModInitializer {

    @Override
    public void onInitialize() {
        PodzolConfig.load(FabricLoader.getInstance().getConfigDir());

        //#if >=26.1.2
        PayloadTypeRegistry.clientboundPlay().register(Packets.Settings.TYPE, Packets.Settings.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(Packets.Noclipper.TYPE, Packets.Noclipper.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(Packets.Wanted.TYPE, Packets.Wanted.CODEC);
        Podzol.cloneStack = (state, level, pos, includeData, player) -> state.getCloneItemStack(level, pos, includeData);
        //#elif >=1.21.1
        PayloadTypeRegistry.playS2C().register(Packets.Settings.TYPE, Packets.Settings.CODEC);
        PayloadTypeRegistry.playS2C().register(Packets.Noclipper.TYPE, Packets.Noclipper.CODEC);
        PayloadTypeRegistry.playC2S().register(Packets.Wanted.TYPE, Packets.Wanted.CODEC);
        //#endif

        //#if >=1.21.1
        Podzol.hasClientMod = player -> ServerPlayNetworking.canSend(player, Packets.Settings.TYPE);
        Podzol.sendSettings = (player, settings) -> ServerPlayNetworking.send(player, settings);
        Podzol.sendNoclipper = (player, noclipper) -> ServerPlayNetworking.send(player, noclipper);
        ServerPlayNetworking.registerGlobalReceiver(Packets.Wanted.TYPE,
                (payload, context) -> Noclip.wanted(context.player(), payload));
        //#else
        Podzol.hasClientMod = player -> ServerPlayNetworking.canSend(player, Packets.SETTINGS);
        Podzol.sendSettings = (player, settings) -> {
            FriendlyByteBuf buf = PacketByteBufs.create();
            settings.write(buf);
            ServerPlayNetworking.send(player, Packets.SETTINGS, buf);
        };
        Podzol.sendNoclipper = (player, noclipper) -> {
            FriendlyByteBuf buf = PacketByteBufs.create();
            noclipper.write(buf);
            ServerPlayNetworking.send(player, Packets.NOCLIPPER, buf);
        };
        ServerPlayNetworking.registerGlobalReceiver(Packets.WANTED, (server, player, handler, buf, sender) -> {
            Packets.Wanted wanted = Packets.Wanted.read(buf); // read now: the buffer is released after this call
            server.execute(() -> Noclip.wanted(player, wanted));
        });
        //#endif
    }
}
