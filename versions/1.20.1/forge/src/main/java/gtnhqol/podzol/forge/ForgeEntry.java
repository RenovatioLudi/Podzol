package gtnhqol.podzol.forge;

import gtnhqol.podzol.Packets;
import gtnhqol.podzol.Podzol;
import gtnhqol.podzol.PodzolConfig;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.IExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.ICustomPacket;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.event.EventNetworkChannel;
import org.apache.commons.lang3.tuple.Pair;

/**
 * Forge 1.20.1 on both sides: the config and the one packet. The channel accepts any remote version and a missing
 * channel too, so a client or a server without Podzol still connects.
 */
@Mod(Podzol.MODID)
public final class ForgeEntry {

    public ForgeEntry() {
        ModLoadingContext.get().registerExtensionPoint(IExtensionPoint.DisplayTest.class,
                () -> new IExtensionPoint.DisplayTest(() -> IExtensionPoint.DisplayTest.IGNORESERVERONLY,
                        (remote, isServer) -> true));
        PodzolConfig.load(FMLPaths.CONFIGDIR.get());

        EventNetworkChannel channel = NetworkRegistry.newEventChannel(Packets.SETTINGS, () -> "1", v -> true,
                v -> true);
        Podzol.hasClientMod = player -> channel.isRemotePresent(player.connection.connection);
        Podzol.sendSettings = (player, settings) -> {
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
            settings.write(buf);
            ICustomPacket<Packet<?>> packet =
                    NetworkDirection.PLAY_TO_CLIENT.buildPacket(Pair.of(buf, 0), Packets.SETTINGS);
            player.connection.send(packet.getThis());
        };

        // the client half is a class of its own so a dedicated server never loads it
        if (FMLEnvironment.dist == Dist.CLIENT) ForgeClient.init(channel);
    }
}
