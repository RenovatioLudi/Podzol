package gtnhqol.podzol.fabric;

import gtnhqol.podzol.Packets;
import gtnhqol.podzol.Podzol;
import gtnhqol.podzol.client.PodzolClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
//#if 1.20.1
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
//#endif

/** Client only: the noclip rule and the server's packets. */
public final class FabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        PodzolClient.init();
        //#if >=1.21.1
        ClientPlayNetworking.registerGlobalReceiver(Packets.Settings.TYPE,
                (payload, context) -> PodzolClient.accept(payload));
        ClientPlayNetworking.registerGlobalReceiver(Packets.Noclipper.TYPE,
                (payload, context) -> PodzolClient.accept(payload));
        Podzol.sendWanted = wanted -> {
            if (ClientPlayNetworking.canSend(Packets.Wanted.TYPE)) ClientPlayNetworking.send(wanted);
        };
        //#else
        ClientPlayNetworking.registerGlobalReceiver(Packets.SETTINGS, (client, handler, buf, sender) -> {
            Packets.Settings settings = Packets.Settings.read(buf); // read now: the buffer is released after this call
            client.execute(() -> PodzolClient.accept(settings));
        });
        ClientPlayNetworking.registerGlobalReceiver(Packets.NOCLIPPER, (client, handler, buf, sender) -> {
            Packets.Noclipper noclipper = Packets.Noclipper.read(buf);
            client.execute(() -> PodzolClient.accept(noclipper));
        });
        Podzol.sendWanted = wanted -> {
            if (!ClientPlayNetworking.canSend(Packets.WANTED)) return;
            FriendlyByteBuf buf = PacketByteBufs.create();
            wanted.write(buf);
            ClientPlayNetworking.send(Packets.WANTED, buf);
        };
        //#endif
    }
}
