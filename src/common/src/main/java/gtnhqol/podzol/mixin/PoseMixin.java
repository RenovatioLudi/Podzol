package gtnhqol.podzol.mixin;

import gtnhqol.podzol.NoclipPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 1.20.1 asks Entity whether a pose fits (later versions ask Player, see PlayerMixin). */
@Mixin(Entity.class)
public abstract class PoseMixin {

    @Inject(method = "canEnterPose", at = @At("HEAD"), cancellable = true)
    private void podzol$fitsWhileNoclipping(Pose pose, CallbackInfoReturnable<Boolean> cir) {
        if (this instanceof NoclipPlayer player && player.podzol$noclipping()) cir.setReturnValue(true);
    }
}
