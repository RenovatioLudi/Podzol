package gtnhqol.podzol.client;

import gtnhqol.podzol.Noclip;
import gtnhqol.podzol.Packets;
import gtnhqol.podzol.Podzol;
import gtnhqol.podzol.PodzolConfig;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** The client's side of noclip: what the current server told us. */
public final class PodzolClient {

    /**
     * The game mode object of the login the values below came from; they do not count after another login. The connection
     * would not do: a proxy moves a 1.20.1 client to another server without closing it.
     */
    private static Object session;
    private static Packets.Settings settings;
    private static final Set<UUID> noclippers = new HashSet<>();

    private PodzolClient() {
    }

    public static void init() {
        Noclip.clientAllows = PodzolClient::allows;
        Noclip.clientPlaceInside = () -> current() && settings != null && settings.noclipPlaceInside();
        Noclip.clientSeesNoclip = player -> player != Minecraft.getInstance().player && current()
                && noclippers.contains(player.getUUID());
    }

    /** The server's settings packet, on the client thread. */
    public static void accept(Packets.Settings received) {
        enter();
        settings = received;
        tellServer();
    }

    /** Another player started or stopped noclipping, on the client thread. */
    public static void accept(Packets.Noclipper received) {
        enter();
        if (received.noclipping()) noclippers.add(received.player());
        else noclippers.remove(received.player());
    }

    /** Sends our own creativeNoclip to the server, if it has Podzol. */
    public static void tellServer() {
        if (current() && settings != null) Podzol.sendWanted.accept(new Packets.Wanted(PodzolConfig.creativeNoclip));
    }

    private static void enter() {
        if (current()) return;
        session = Minecraft.getInstance().gameMode;
        settings = null;
        noclippers.clear();
    }

    private static boolean current() {
        return session != null && session == Minecraft.getInstance().gameMode;
    }

    private static boolean allows(Player player) {
        return player == Minecraft.getInstance().player && PodzolConfig.creativeNoclip
                && current() && settings != null && settings.creativeNoclip();
    }

    /** noPhysics from any source, for a player that is not a spectator. */
    public static boolean noclipping(Player player) {
        return player != null && player.noPhysics && !player.isSpectator();
    }

    public static boolean hideOverlays(Player player) {
        return PodzolConfig.noclipHideOverlays && noclipping(player);
    }
}
