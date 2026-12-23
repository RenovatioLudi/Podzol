package gtnhqol.podzol.mixin;

//#if 1.20.1
import gtnhqol.podzol.client.FastLang;
//#endif
import gtnhqol.podzol.client.LongPick;
import net.minecraft.client.Minecraft;
//#if 1.20.1
import net.minecraft.client.searchtree.SearchRegistry;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
//#endif
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
//#if 1.20.1
import org.spongepowered.asm.mixin.Final;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * pickBlockRange. The crosshair target becomes the far block only while vanilla's pick block runs.
 */
//#if 1.20.1
@Mixin(Minecraft.class)
public abstract class MinecraftMixin implements FastLang.SearchReload {

    @Shadow
    @Final
    private SearchRegistry searchRegistry;
    @Shadow
    @Final
    private ReloadableResourceManager resourceManager;

    @Override
    public void podzol$reloadSearch() {
        searchRegistry.onResourceManagerReload(resourceManager);
    }
//#else
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
//#endif

    @Shadow
    public HitResult hitResult;

    /** The far block, while pick block runs, and the miss it replaced. */
    @Unique
    private BlockHitResult podzol$far;
    @Unique
    private HitResult podzol$miss;

    //#if >=26.1.2
    @Inject(method = "pickBlockOrEntity", at = @At("HEAD"))
    //#else
    @Inject(method = "pickBlock", at = @At("HEAD"))
    //#endif
    private void podzol$extendReach(CallbackInfo ci) {
        podzol$far = LongPick.find((Minecraft) (Object) this);
        if (podzol$far != null) {
            podzol$miss = hitResult;
            hitResult = podzol$far;
        }
    }

    //#if >=26.1.2
    @Inject(method = "pickBlockOrEntity", at = @At("RETURN"))
    //#else
    @Inject(method = "pickBlock", at = @At("RETURN"))
    //#endif
    private void podzol$restoreTarget(CallbackInfo ci) {
        podzol$restore();
    }

    //#if >=26.1.2
    /** Vanilla would ask the server, which refuses a block out of reach. Loader input events have already run. */
    @Inject(method = "pickBlockOrEntity", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;handlePickItemFromBlock(Lnet/minecraft/core/BlockPos;Z)V"),
            cancellable = true, require = 0, expect = 1)
    private void podzol$pickOnClient(CallbackInfo ci) {
        if (podzol$far != null && hitResult == podzol$far) {
            LongPick.pick((Minecraft) (Object) this, podzol$far);
            podzol$restore();
            ci.cancel();
        }
    }
    //#endif

    @Unique
    private void podzol$restore() {
        if (podzol$far != null && hitResult == podzol$far) hitResult = podzol$miss;
        podzol$far = null;
        podzol$miss = null;
    }
}
