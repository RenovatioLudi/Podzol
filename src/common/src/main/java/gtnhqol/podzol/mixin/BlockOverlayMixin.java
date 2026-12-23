package gtnhqol.podzol.mixin;

import gtnhqol.podzol.PodzolConfig;
import gtnhqol.podzol.client.PodzolClient;
//#if >=26.3
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.extract.LevelExtractor;
//#else
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.world.entity.player.Player;
//#endif
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * noclipHideOverlays, block overlay: vanilla already hides it for any player with noPhysics. With the option off, a
 * noclipping player who is not a spectator gets it back.
 */
//#if >=26.3
@Mixin(LevelExtractor.class)
//#else
@Mixin(ScreenEffectRenderer.class)
//#endif
public abstract class BlockOverlayMixin {

    //#if <=1.21.1
    @Redirect(method = "renderScreenEffect", require = 0, expect = 1, at = @At(value = "FIELD", opcode = Opcodes.GETFIELD,
            target = "Lnet/minecraft/world/entity/player/Player;noPhysics:Z"))
    private static boolean podzol$blockOverlay(Player player) {
        return player.noPhysics && (PodzolConfig.noclipHideOverlays || !PodzolClient.noclipping(player));
    }
    //#elif <=26.1.2
    @Redirect(method = "renderScreenEffect", require = 0, expect = 1, at = @At(value = "FIELD", opcode = Opcodes.GETFIELD,
            target = "Lnet/minecraft/world/entity/player/Player;noPhysics:Z"))
    private boolean podzol$blockOverlay(Player player) {
        return player.noPhysics && (PodzolConfig.noclipHideOverlays || !PodzolClient.noclipping(player));
    }
    //#elif <=26.2
    // NeoForge renames the method and keeps a delegating one under vanilla's name
    @Redirect(method = {"getViewBlockingState", "getViewBlockingStateAndPos"}, require = 0, expect = 1,
            at = @At(value = "FIELD", opcode = Opcodes.GETFIELD,
                    target = "Lnet/minecraft/world/entity/player/Player;noPhysics:Z"))
    private static boolean podzol$blockOverlay(Player player) {
        return player.noPhysics && (PodzolConfig.noclipHideOverlays || !PodzolClient.noclipping(player));
    }
    //#else
    @Redirect(method = {"getViewBlockingState", "getViewBlockingStateAndPos"}, require = 0, expect = 1,
            at = @At(value = "FIELD", opcode = Opcodes.GETFIELD,
                    target = "Lnet/minecraft/client/player/LocalPlayer;noPhysics:Z"))
    private static boolean podzol$blockOverlay(LocalPlayer player) {
        return player.noPhysics && (PodzolConfig.noclipHideOverlays || !PodzolClient.noclipping(player));
    }
    //#endif
}
