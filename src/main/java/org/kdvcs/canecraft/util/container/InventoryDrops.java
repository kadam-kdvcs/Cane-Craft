package org.kdvcs.canecraft.util.container;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.ItemStackHandler;

public final class InventoryDrops {
    private InventoryDrops() {}

    public static void dropAll(Level level, BlockPos pos, ItemStackHandler handler) {
        if (level == null || level.isClientSide) return;

        SimpleContainer inv = new SimpleContainer(handler.getSlots());
        for (int i = 0; i < handler.getSlots(); i++) {
            inv.setItem(i, handler.getStackInSlot(i));
        }
        Containers.dropContents(level, pos, inv);
    }
}
