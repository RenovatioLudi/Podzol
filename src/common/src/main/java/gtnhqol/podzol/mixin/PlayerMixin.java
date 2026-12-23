package gtnhqol.podzol.mixin;

import gtnhqol.podzol.Noclip;
import gtnhqol.podzol.NoclipPlayer;
import gtnhqol.podzol.Packets;
import gtnhqol.podzol.Podzol;
import gtnhqol.podzol.PodzolConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
//#if >=1.21.1
import net.minecraft.world.entity.Pose;
//#endif
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#if >=1.21.1
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//#endif

/** creativeNoclip and noclipPlaceInside. Runs on both sides. */
@Mixin(Player.class)
public abstract class PlayerMixin extends LivingEntity implements NoclipPlayer {

    /** Podzol's noclip is on for this player. */
    @Unique
    private boolean podzol$noclip;
    /** This player stopped blocking placement because of us, so we are the ones to undo it. */
    @Unique
    private boolean podzol$unblocked;
    /** Server side: the settings this player's client last got, or -1. */
    @Unique
    private int podzol$sent = -1;

    private PlayerMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean podzol$noclipping() {
        return podzol$noclip;
    }

    /** Vanilla sets noPhysics from spectator mode every tick, so noclip ends by itself when we stop setting it. */
    @Inject(method = "tick", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD,
            target = "Lnet/minecraft/world/entity/player/Player;noPhysics:Z", shift = At.Shift.AFTER))
    private void podzol$noclip(CallbackInfo ci) {
        podzol$noclip = Noclip.active((Player) (Object) this);
        if (podzol$noclip) {
            noPhysics = true;
            // 1.7.10 never set onGround while noClip was on; without this, flying down through a floor ends flight
            setOnGround(false);
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void podzol$afterTick(CallbackInfo ci) {
        Player self = (Player) (Object) this;
        // noclipPlaceInside counts no-clip from anywhere, not only ours; spectators never block placement anyway
        boolean pass = noPhysics && !self.isSpectator() && Noclip.placeInside(self);
        if (pass && blocksBuilding) {
            blocksBuilding = false;
            podzol$unblocked = true;
        } else if (!pass && podzol$unblocked) {
            blocksBuilding = true;
            podzol$unblocked = false;
        }

        if (self instanceof ServerPlayer server) {
            int settings = (PodzolConfig.creativeNoclip ? 1 : 0) | (PodzolConfig.noclipPlaceInside ? 2 : 0);
            if (settings != podzol$sent && Podzol.hasClientMod.test(server)) {
                podzol$sent = settings;
                Podzol.sendSettings.accept(server,
                        new Packets.Settings(PodzolConfig.creativeNoclip, PodzolConfig.noclipPlaceInside));
            }
        }
    }

    //#if >=1.21.1
    /** A noclipping player fits anywhere, so vanilla does not force the crouching or swimming pose inside blocks. */
    @Inject(method = "canPlayerFitWithinBlocksAndEntitiesWhen", at = @At("HEAD"), cancellable = true)
    private void podzol$fitsWhileNoclipping(Pose pose, CallbackInfoReturnable<Boolean> cir) {
        if (podzol$noclip) cir.setReturnValue(true);
    }
    //#endif
}
