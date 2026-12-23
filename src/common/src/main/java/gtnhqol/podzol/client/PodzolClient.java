package gtnhqol.podzol.client;

import gtnhqol.podzol.Noclip;
import gtnhqol.podzol.Packets;
import gtnhqol.podzol.PodzolConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** The client's side of noclip: what the current server told us. */
public final class PodzolClient {

    /** The connection the settings below came from; they do not count on any other. */
    private static Object connection;
    private static Packets.Settings settings;

    private PodzolClient() {
    }

    public static void init() {
        Noclip.clientAllows = PodzolClient::allows;
        Noclip.clientPlaceInside = () -> current() && settings.noclipPlaceInside();
    }

    /** The server's settings packet, on the client thread. */
    public static void accept(Packets.Settings received) {
        connection = Minecraft.getInstance().getConnection();
        settings = received;
    }

    private static boolean current() {
        return connection != null && connection == Minecraft.getInstance().getConnection();
    }

    private static boolean allows(Player player) {
        return player == Minecraft.getInstance().player && PodzolConfig.creativeNoclip
                && current() && settings.creativeNoclip();
    }

    /** noPhysics from any source, for a player that is not a spectator. */
    public static boolean noclipping(Player player) {
        return player != null && player.noPhysics && !player.isSpectator();
    }

    public static boolean hideOverlays(Player player) {
        return PodzolConfig.noclipHideOverlays && noclipping(player);
    }
}
