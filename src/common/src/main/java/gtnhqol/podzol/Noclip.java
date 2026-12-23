package gtnhqol.podzol;

import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;

/**
 * Who noclips, and whether a noclipping player blocks placement. Noclip needs both sides: the server rejects movement
 * into blocks unless it lets the player through, so each side only does it when it knows the other one has the mod.
 */
public final class Noclip {

    /** Client side, set by the client: whether this player may noclip on the current server. */
    public static Predicate<Player> clientAllows = player -> false;
    /** Client side, set by the client: the current server's noclipPlaceInside. */
    public static BooleanSupplier clientPlaceInside = () -> false;

    private Noclip() {
    }

    /** The original's condition. Creative abilities only, so survival and adventure players never match. */
    public static boolean wants(boolean enabled, boolean creative, boolean flying, boolean spectator) {
        return enabled && creative && flying && !spectator;
    }

    public static boolean active(Player player) {
        Abilities abilities = player.getAbilities();
        if (!wants(PodzolConfig.creativeNoclip, abilities.instabuild, abilities.flying, player.isSpectator())) {
            return false;
        }
        if (player.level().isClientSide()) return clientAllows.test(player);
        return player instanceof ServerPlayer server && Podzol.hasClientMod.test(server);
    }

    public static boolean placeInside(Player player) {
        return player.level().isClientSide() ? clientPlaceInside.getAsBoolean() : PodzolConfig.noclipPlaceInside;
    }
}
