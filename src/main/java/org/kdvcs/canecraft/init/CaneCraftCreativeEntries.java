package org.kdvcs.canecraft.init;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import org.kdvcs.canecraft.fluid.CaneCraftFluids;
import org.kdvcs.canecraft.item.base.FluidBottleItem;
import org.kdvcs.canecraft.util.tab.CreativeTabStacks;

public final class CaneCraftCreativeEntries {

    private CaneCraftCreativeEntries() {}

    public static void populate(CreativeModeTab.Output output) {

        output.accept(CaneCraftItems.FLUID_BOTTLE.get());
        addFluidBottles(output);
        output.accept(CaneCraftItems.PEELED_SUGAR_CANE.get());
        output.accept(CaneCraftItems.BAGASSE.get());
        output.accept(CaneCraftItems.BROWN_SUGAR.get());
        output.accept(CaneCraftBlocks.CANE_PEELING_TABLE.get());
        output.accept(CaneCraftBlocks.JUICER.get());
        output.accept(CaneCraftBlocks.BOILING_POT.get());

    }

    private static void addFluidBottles(CreativeModeTab.Output output) {
        bottle(output, CaneCraftFluids.SOURCE_CANE_JUICE.get());
        bottle(output, CaneCraftFluids.SOURCE_CANE_SYRUP.get());
        bottle(output, CaneCraftFluids.SOURCE_MOLASSES.get());
    }

    private static void bottle(CreativeModeTab.Output output,
                               Fluid fluid) {

        output.accept(
                CreativeTabStacks.fluidBottle(
                        CaneCraftItems.FLUID_BOTTLE.get(),
                        new FluidStack(fluid, FluidBottleItem.CAPACITY)
                )
        );
    }
}