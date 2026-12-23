package gtnhqol.podzol;

import java.util.UUID;
//#if >=1.21.1
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//#else
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
//#endif

/**
 * Three small packets. Server to client: {@link Settings}, the server's two noclip settings (receiving it tells the client
 * that the server has Podzol), and {@link Noclipper}, another player who started or stopped noclipping. Client to server:
 * {@link Wanted}, the client's own creativeNoclip.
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

    public record Noclipper(UUID player, boolean noclipping) implements CustomPacketPayload {
        public static final Type<Noclipper> TYPE = new Type<>(Podzol.id("noclipper"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Noclipper> CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, Noclipper::player,
                ByteBufCodecs.BOOL, Noclipper::noclipping, Noclipper::new);

        @Override
        public Type<Noclipper> type() {
            return TYPE;
        }
    }

    public record Wanted(boolean creativeNoclip) implements CustomPacketPayload {
        public static final Type<Wanted> TYPE = new Type<>(Podzol.id("wanted"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Wanted> CODEC =
                StreamCodec.composite(ByteBufCodecs.BOOL, Wanted::creativeNoclip, Wanted::new);

        @Override
        public Type<Wanted> type() {
            return TYPE;
        }
    }
    //#else
    public static final ResourceLocation SETTINGS = Podzol.id("settings");
    public static final ResourceLocation NOCLIPPER = Podzol.id("noclipper");
    public static final ResourceLocation WANTED = Podzol.id("wanted");

    public record Settings(boolean creativeNoclip, boolean noclipPlaceInside) {
        public void write(FriendlyByteBuf buf) {
            buf.writeBoolean(creativeNoclip);
            buf.writeBoolean(noclipPlaceInside);
        }

        public static Settings read(FriendlyByteBuf buf) {
            return new Settings(buf.readBoolean(), buf.readBoolean());
        }
    }

    public record Noclipper(UUID player, boolean noclipping) {
        public void write(FriendlyByteBuf buf) {
            buf.writeUUID(player);
            buf.writeBoolean(noclipping);
        }

        public static Noclipper read(FriendlyByteBuf buf) {
            return new Noclipper(buf.readUUID(), buf.readBoolean());
        }
    }

    public record Wanted(boolean creativeNoclip) {
        public void write(FriendlyByteBuf buf) {
            buf.writeBoolean(creativeNoclip);
        }

        public static Wanted read(FriendlyByteBuf buf) {
            return new Wanted(buf.readBoolean());
        }
    }
    //#endif
}
