package gtnhqol.podzol.forge;

import gtnhqol.podzol.Packets;
import gtnhqol.podzol.client.PodzolClient;
import gtnhqol.podzol.client.PodzolConfigScreen;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.event.EventNetworkChannel;

final class ForgeClient {

    private ForgeClient() {
    }

    static void init(EventNetworkChannel channel) {
        PodzolClient.init();
        channel.addListener((NetworkEvent.ServerCustomPayloadEvent event) -> {
            NetworkEvent.Context context = event.getSource().get();
            context.setPacketHandled(true);
            Packets.Settings settings = Packets.Settings.read(event.getPayload()); // released after this call
            context.enqueueWork(() -> PodzolClient.accept(settings));
        });
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new PodzolConfigScreen(parent)));
    }
}
