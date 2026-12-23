package gtnhqol.podzol.neoforge.mixin;

import gtnhqol.podzol.client.PodzolClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * noclipHideOverlays on NeoForge 26.1.2, which draws the fluid type's overlay (water's too) for a player without
 * physics, outside the spectator check the shared mixin turns off.
 */
@Mixin(ScreenEffectRenderer.class)
public abstract class FluidOverlayMixin {

    @Redirect(method = "renderScreenEffect", require = 0, expect = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/EntityFluidInteraction;getFirstEyeInFluid()"
                    + "Lnet/neoforged/neoforge/fluids/FluidType;"))
    private FluidType podzol$noFluidOverlay(EntityFluidInteraction interaction) {
        return PodzolClient.hideOverlays(Minecraft.getInstance().player)
                ? NeoForgeMod.EMPTY_TYPE.value() : interaction.getFirstEyeInFluid();
    }
}
