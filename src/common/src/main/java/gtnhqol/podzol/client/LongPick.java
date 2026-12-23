package gtnhqol.podzol.client;

//#if >=26.1.2
import com.mojang.logging.LogUtils;
//#endif
import gtnhqol.podzol.PodzolConfig;
//#if >=26.1.2
import gtnhqol.podzol.Podzol;
import java.util.ArrayList;
import java.util.List;
//#endif
import net.minecraft.client.Minecraft;
//#if >=26.1.2
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ProblemReporter;
//#endif
import net.minecraft.world.entity.Entity;
//#if >=26.1.2
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
//#endif
import net.minecraft.world.level.ClipContext;
//#if >=26.1.2
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
//#endif
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** pickBlockRange: creative pick block reaches further when nothing is in normal reach. */
public final class LongPick {

    private LongPick() {
    }

    /** The far block to pick, or null to leave vanilla alone. */
    public static BlockHitResult find(Minecraft mc) {
        int range = PodzolConfig.pickBlockRange;
        Entity camera = mc.getCameraEntity();
        if (range <= 0 || mc.player == null || mc.level == null || camera == null) return null;
        if (!mc.player.getAbilities().instabuild || mc.hitResult == null
                || mc.hitResult.getType() != HitResult.Type.MISS) return null;

        Vec3 eye = camera.getEyePosition(1.0F);
        Vec3 end = eye.add(camera.getViewVector(1.0F).scale(range));
        BlockHitResult hit = mc.level.clip(
                new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, camera));
        return hit.getType() == HitResult.Type.BLOCK ? hit : null;
    }

    //#if >=26.1.2
    /**
     * From 26.x vanilla asks the server to pick a block, and the server refuses one out of reach. This does the same
     * pick on the client, as 1.21.1 vanilla did, so it also works on a server without Podzol.
     */
    public static void pick(Minecraft mc, BlockHitResult hit) {
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) return;
        boolean includeData = mc.hasControlDown();
        ItemStack stack = Podzol.cloneStack.of(state, level, pos, includeData, player);
        if (stack.isEmpty()) return;
        if (includeData && state.hasBlockEntity()) addBlockData(level, pos, stack);
        if (!stack.isItemEnabled(level.enabledFeatures())) return;

        Inventory inventory = player.getInventory();
        List<ItemStack> before = new ArrayList<>(Inventory.INVENTORY_SIZE);
        for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) before.add(inventory.getItem(i).copy());

        int slot = inventory.findSlotMatchingItem(stack);
        if (slot == -1) {
            inventory.addAndPickItem(stack);
        } else if (Inventory.isHotbarSlot(slot)) {
            inventory.setSelectedSlot(slot);
        } else {
            inventory.pickSlot(slot);
        }

        // creative mode: tell the server about every slot that changed (menu slots 36-44 are the hotbar)
        for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
            ItemStack now = inventory.getItem(i);
            if (!ItemStack.matches(before.get(i), now)) {
                mc.gameMode.handleCreativeModeItemAdd(now, i < 9 ? 36 + i : i);
            }
        }
    }

    /** Ctrl + pick block: the block entity data the client has goes into the item. */
    private static void addBlockData(ClientLevel level, BlockPos pos, ItemStack stack) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity == null) return;
        try (ProblemReporter.ScopedCollector reporter =
                new ProblemReporter.ScopedCollector(blockEntity.problemPath(), LogUtils.getLogger())) {
            TagValueOutput output = TagValueOutput.createWithContext(reporter, level.registryAccess());
            blockEntity.saveCustomOnly(output);
            blockEntity.removeComponentsFromTag(output);
            BlockItem.setBlockEntityData(stack, blockEntity.getType(), output);
            stack.applyComponents(blockEntity.collectComponents());
        }
    }
    //#endif
}
