package gtnhqol.podzol;

//#if >=1.21.1
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//#else
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
//#endif

/**
 * One packet, server to client: the server's two noclip settings. Receiving it tells the client that the server has
 * Podzol. A client that accepts it tells the server the same about the client.
 */
public final class Packets {

    private Packets() {
    }

    //#if >=1.21.1
    public record Settings(boolean creativeNoclip, boolean noclipPlaceInside) implements CustomPacketPayload {
        public static final Type<Settings> TYPE = new Type<>(Podzol.id("settings"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Settings> CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, Settings::creativeNoclip,
                ByteBufCodecs.BOOL, Settings::noclipPlaceInside, Settings::new);

        @Override
        public Type<Settings> type() {
            return TYPE;
        }
    }
    //#else
    public static final ResourceLocation SETTINGS = Podzol.id("settings");

    public record Settings(boolean creativeNoclip, boolean noclipPlaceInside) {
        public void write(FriendlyByteBuf buf) {
            buf.writeBoolean(creativeNoclip);
            buf.writeBoolean(noclipPlaceInside);
        }

        public static Settings read(FriendlyByteBuf buf) {
            return new Settings(buf.readBoolean(), buf.readBoolean());
        }
    }
    //#endif
}
