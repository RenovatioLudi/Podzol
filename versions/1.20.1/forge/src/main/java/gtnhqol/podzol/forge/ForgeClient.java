package gtnhqol.podzol.forge;

import gtnhqol.podzol.Packets;
import gtnhqol.podzol.Podzol;
import gtnhqol.podzol.client.PodzolClient;
import gtnhqol.podzol.client.PodzolConfigScreen;
import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.network.ICustomPacket;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.event.EventNetworkChannel;
import org.apache.commons.lang3.tuple.Pair;

final class ForgeClient {

    private ForgeClient() {
    }

    static void init(EventNetworkChannel settingsChannel, EventNetworkChannel noclipperChannel) {
        PodzolClient.init();
        settingsChannel.addListener((NetworkEvent.ServerCustomPayloadEvent event) -> {
            NetworkEvent.Context context = event.getSource().get();
            context.setPacketHandled(true);
            Packets.Settings settings = Packets.Settings.read(event.getPayload()); // released after this call
            context.enqueueWork(() -> PodzolClient.accept(settings));
        });
        noclipperChannel.addListener((NetworkEvent.ServerCustomPayloadEvent event) -> {
            NetworkEvent.Context context = event.getSource().get();
            context.setPacketHandled(true);
            Packets.Noclipper noclipper = Packets.Noclipper.read(event.getPayload());
            context.enqueueWork(() -> PodzolClient.accept(noclipper));
        });
        Podzol.sendWanted = wanted -> {
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
            wanted.write(buf);
            ICustomPacket<Packet<?>> packet =
                    NetworkDirection.PLAY_TO_SERVER.buildPacket(Pair.of(buf, 0), Packets.WANTED);
            Minecraft.getInstance().getConnection().send(packet.getThis());
        };
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new PodzolConfigScreen(parent)));
    }
}
