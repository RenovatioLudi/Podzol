package gtnhqol.podzol.forge;

import gtnhqol.podzol.Noclip;
import gtnhqol.podzol.Packets;
import gtnhqol.podzol.Podzol;
import gtnhqol.podzol.PodzolConfig;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.IExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.ICustomPacket;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.event.EventNetworkChannel;
import org.apache.commons.lang3.tuple.Pair;

/**
 * Forge 1.20.1 on both sides: the config and the packets. The channels accept any remote version and a missing
 * channel too, so a client or a server without Podzol still connects.
 */
@Mod(Podzol.MODID)
public final class ForgeEntry {

    public ForgeEntry() {
        ModLoadingContext.get().registerExtensionPoint(IExtensionPoint.DisplayTest.class,
                () -> new IExtensionPoint.DisplayTest(() -> IExtensionPoint.DisplayTest.IGNORESERVERONLY,
                        (remote, isServer) -> true));
        PodzolConfig.load(FMLPaths.CONFIGDIR.get());

        EventNetworkChannel settingsChannel = channel(Packets.SETTINGS);
        EventNetworkChannel noclipperChannel = channel(Packets.NOCLIPPER);
        EventNetworkChannel wantedChannel = channel(Packets.WANTED);
        Podzol.hasClientMod = player -> settingsChannel.isRemotePresent(player.connection.connection);
        Podzol.sendSettings = (player, settings) -> {
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
            settings.write(buf);
            send(player, Packets.SETTINGS, buf);
        };
        Podzol.sendNoclipper = (player, noclipper) -> {
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
            noclipper.write(buf);
            send(player, Packets.NOCLIPPER, buf);
        };
        wantedChannel.addListener((NetworkEvent.ClientCustomPayloadEvent event) -> {
            NetworkEvent.Context context = event.getSource().get();
            context.setPacketHandled(true);
            Packets.Wanted wanted = Packets.Wanted.read(event.getPayload()); // released after this call
            ServerPlayer player = context.getSender();
            if (player != null) context.enqueueWork(() -> Noclip.wanted(player, wanted));
        });

        // the client half is a class of its own so a dedicated server never loads it
        if (FMLEnvironment.dist == Dist.CLIENT) ForgeClient.init(settingsChannel, noclipperChannel);
    }

    private static EventNetworkChannel channel(ResourceLocation name) {
        return NetworkRegistry.newEventChannel(name, () -> "1", v -> true, v -> true);
    }

    private static void send(ServerPlayer player, ResourceLocation channel, FriendlyByteBuf buf) {
        ICustomPacket<Packet<?>> packet = NetworkDirection.PLAY_TO_CLIENT.buildPacket(Pair.of(buf, 0), channel);
        player.connection.send(packet.getThis());
    }
}
