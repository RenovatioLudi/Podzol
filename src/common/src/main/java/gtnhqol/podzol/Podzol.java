package gtnhqol.podzol;

import com.mojang.logging.LogUtils;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
//#if >=26.1.2
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
//#else
import net.minecraft.resources.ResourceLocation;
//#endif
import net.minecraft.server.level.ServerPlayer;
//#if >=26.1.2
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
//#endif
import org.slf4j.Logger;

/** The mod id and the few things each loader has to supply. */
public final class Podzol {

    public static final String MODID = "podzol";
    public static final Logger LOGGER = LogUtils.getLogger();

    /** Server side: whether this player's client has Podzol (it accepts our packet). */
    public static Predicate<ServerPlayer> hasClientMod = player -> false;
    /** Server side: sends the server's noclip settings to a client that has Podzol. */
    public static BiConsumer<ServerPlayer, Packets.Settings> sendSettings = (player, settings) -> {
    };
    /** Server side: tells a client that has Podzol about another player's noclip. */
    public static BiConsumer<ServerPlayer, Packets.Noclipper> sendNoclipper = (player, noclipper) -> {
    };
    /** Client side, set by the client: sends the client's own creativeNoclip to a server that has Podzol. */
    public static Consumer<Packets.Wanted> sendWanted = wanted -> {
    };

    //#if >=26.1.2
    /** The stack pick block gives for a block; the loaders name this method differently. */
    public interface CloneStack {
        ItemStack of(BlockState state, Level level, BlockPos pos, boolean includeData, Player player);
    }

    public static CloneStack cloneStack = (state, level, pos, includeData, player) -> ItemStack.EMPTY;
    //#endif

    private Podzol() {
    }

    //#if >=26.1.2
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }
    //#elif >=1.21.1
    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
    //#else
    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }
    //#endif
}
