package gtnhqol.podzol.mixin;

import gtnhqol.podzol.client.PodzolClient;
//#if <=26.2
import net.minecraft.client.player.LocalPlayer;
//#else
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.objectweb.asm.Opcodes;
//#endif
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * noclipHideOverlays, water and fire: vanilla hides them for spectators, so a noclipping player counts as one here.
 * The block overlay is BlockOverlayMixin.
 */
@Mixin(ScreenEffectRenderer.class)
public abstract class OverlayMixin {

    //#if <=1.21.1
    @Redirect(method = "renderScreenEffect", require = 0, expect = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isSpectator()Z"))
    private static boolean podzol$hideFluidAndFire(LocalPlayer player) {
        return player.isSpectator() || PodzolClient.hideOverlays(player);
    }
    //#elif <=26.1.2
    @Redirect(method = "renderScreenEffect", require = 0, expect = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isSpectator()Z"))
    private boolean podzol$hideFluidAndFire(LocalPlayer player) {
        return player.isSpectator() || PodzolClient.hideOverlays(player);
    }
    //#elif <=26.2
    @Redirect(method = "submit", require = 0, expect = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isSpectator()Z"))
    private boolean podzol$hideFluidAndFire(LocalPlayer player) {
        return player.isSpectator() || PodzolClient.hideOverlays(player);
    }
    //#else
    @Redirect(method = "submit", require = 0, expect = 1, at = @At(value = "FIELD", opcode = Opcodes.GETFIELD,
            target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;isSpectator:Z"))
    private boolean podzol$hideFluidAndFire(AvatarRenderState state) {
        return state.isSpectator || PodzolClient.hideOverlays(Minecraft.getInstance().player);
    }
    //#endif
}
