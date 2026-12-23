package gtnhqol.podzol.fabric;

import gtnhqol.podzol.Packets;
import gtnhqol.podzol.client.PodzolClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** Client only: the noclip rule and the server's settings. */
public final class FabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        PodzolClient.init();
        //#if >=1.21.1
        ClientPlayNetworking.registerGlobalReceiver(Packets.Settings.TYPE,
                (payload, context) -> PodzolClient.accept(payload));
        //#else
        ClientPlayNetworking.registerGlobalReceiver(Packets.SETTINGS, (client, handler, buf, sender) -> {
            Packets.Settings settings = Packets.Settings.read(buf); // read now: the buffer is released after this call
            client.execute(() -> PodzolClient.accept(settings));
        });
        //#endif
    }
}
