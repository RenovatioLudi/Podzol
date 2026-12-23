package gtnhqol.podzol.mixin;

import gtnhqol.podzol.NoclipPlayer;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A game mode switch out of creative ends noclip in the same moment, not a tick later. */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

    @Inject(method = "onUpdateAbilities", at = @At("HEAD"))
    private void podzol$endNoclip(CallbackInfo ci) {
        ((NoclipPlayer) this).podzol$abilitiesChanged();
    }
}
