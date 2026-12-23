package gtnhqol.podzol.mixin;

import gtnhqol.podzol.PodzolConfig;
import net.minecraft.client.Minecraft;
//#if >=26.2
import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
//#else
import net.minecraft.client.renderer.LevelRenderer;
//#endif
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//#if >=26.2
import org.spongepowered.asm.mixin.injection.Redirect;
//#else
import org.spongepowered.asm.mixin.injection.ModifyVariable;
//#endif

/**
 * noclipHideInsideFaces. With the camera inside a solid block, occlusion culling drops whole chunk sections; vanilla
 * turns it off there for spectators only. A noclipping camera gets the same.
 */
//#if >=26.2
@Mixin(Camera.class)
//#else
@Mixin(LevelRenderer.class)
//#endif
public abstract class CullingMixin {

    private static boolean podzol$cameraNoclips() {
        Entity camera = Minecraft.getInstance().getCameraEntity();
        return PodzolConfig.noclipHideInsideFaces && camera != null && camera.noPhysics;
    }

    //#if >=26.2
    @Redirect(method = "extractRenderState", require = 0, expect = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isSpectator()Z"))
    private boolean podzol$cullLikeSpectator(LocalPlayer player) {
        return player.isSpectator() || podzol$cameraNoclips();
    }
    //#elif >=26.1.2
    @ModifyVariable(method = "cullTerrain", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0, expect = 1)
    private boolean podzol$cullLikeSpectator(boolean spectator) {
        return spectator || podzol$cameraNoclips();
    }
    //#else
    // the second boolean: (camera, frustum, hasCapturedFrustum, isSpectator)
    @ModifyVariable(method = "setupRender", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0, expect = 1)
    private boolean podzol$cullLikeSpectator(boolean spectator) {
        return spectator || podzol$cameraNoclips();
    }
    //#endif
}
