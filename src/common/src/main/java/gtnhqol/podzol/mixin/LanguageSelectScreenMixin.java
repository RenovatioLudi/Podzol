package gtnhqol.podzol.mixin;

import gtnhqol.podzol.client.FastLang;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
//#if 1.20.1
import net.minecraft.client.gui.screens.LanguageSelectScreen;
//#else
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** fastLang. Another mod that replaces the same call wins: nothing is required here. */
@Mixin(LanguageSelectScreen.class)
public abstract class LanguageSelectScreenMixin {

    @Redirect(method = "onDone", require = 0, expect = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;reloadResourcePacks()Ljava/util/concurrent/CompletableFuture;"))
    private CompletableFuture<Void> podzol$reloadLanguageOnly(Minecraft mc) {
        return FastLang.reload(mc) ? CompletableFuture.completedFuture(null) : mc.reloadResourcePacks();
    }
}
