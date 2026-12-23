package gtnhqol.podzol;

import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;

/**
 * Who noclips, and whether a noclipping player blocks placement. Noclip needs both sides: the server rejects movement
 * into blocks unless it lets the player through, so each side only does it when it knows the other one has the mod and
 * has creativeNoclip on.
 */
public final class Noclip {

    /** Client side, set by the client: whether this player may noclip on the current server. */
    public static Predicate<Player> clientAllows = player -> false;
    /** Client side, set by the client: whether the server says this other player is noclipping. */
    public static Predicate<Player> clientSeesNoclip = player -> false;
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
        return player instanceof ServerPlayer server && ((NoclipPlayer) server).podzol$wanted()
                && Podzol.hasClientMod.test(server);
    }

    public static boolean placeInside(Player player) {
        return player.level().isClientSide() ? clientPlaceInside.getAsBoolean() : PodzolConfig.noclipPlaceInside;
    }

    /** Server side: tells every other client with Podzol that {@code who} started or stopped noclipping. */
    public static void announce(ServerPlayer who, boolean noclipping) {
        Packets.Noclipper packet = new Packets.Noclipper(who.getUUID(), noclipping);
        for (ServerPlayer other : who.level().getServer().getPlayerList().getPlayers()) {
            if (other != who && Podzol.hasClientMod.test(other)) Podzol.sendNoclipper.accept(other, packet);
        }
    }

    /** Server side: tells a client that has just joined, or respawned, who is noclipping now. */
    public static void tellAbout(ServerPlayer newcomer) {
        for (ServerPlayer other : newcomer.level().getServer().getPlayerList().getPlayers()) {
            if (other != newcomer && ((NoclipPlayer) other).podzol$noclipping()) {
                Podzol.sendNoclipper.accept(newcomer, new Packets.Noclipper(other.getUUID(), true));
            }
        }
    }

    /** Server side: the client's own creativeNoclip arrived. */
    public static void wanted(ServerPlayer player, Packets.Wanted wanted) {
        ((NoclipPlayer) player).podzol$setWanted(wanted.creativeNoclip());
    }
}
