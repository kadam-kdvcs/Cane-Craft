package org.kdvcs.canecraft.util.tab;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

public final class CreativeTabStacks {
    private CreativeTabStacks() {}

    public static ItemStack fluidBottle(Item bottleItem, FluidStack fluid, String tagKey) {
        ItemStack stack = new ItemStack(bottleItem);
        writeFluid(stack, fluid, tagKey);
        return stack;
    }

    public static ItemStack fluidBottle(Item bottleItem, FluidStack fluid) {
        return fluidBottle(bottleItem, fluid, "Fluid");
    }

    public static void writeFluid(ItemStack stack, @Nullable FluidStack fluid, String tagKey) {
        if (fluid == null || fluid.isEmpty()) return;
        CompoundTag root = stack.getOrCreateTag();
        CompoundTag fluidTag = new CompoundTag();
        fluid.writeToNBT(fluidTag);
        root.put(tagKey, fluidTag);
    }
}