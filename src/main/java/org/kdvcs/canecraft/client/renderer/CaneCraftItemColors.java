package org.kdvcs.canecraft.client.renderer;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fluids.FluidStack;
import org.kdvcs.canecraft.CaneCraft;
import org.kdvcs.canecraft.client.color.FluidTintCache;
import org.kdvcs.canecraft.fluid.CaneCraftFluids;
import org.kdvcs.canecraft.fluid.CaneCraftFluidTypes;
import org.kdvcs.canecraft.init.CaneCraftItems;
import org.kdvcs.canecraft.item.base.FluidBottleItem;

@Mod.EventBusSubscriber(modid = CaneCraft.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class CaneCraftItemColors {

    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        event.register(CaneCraftItemColors::getBottleTint,
                CaneCraftItems.FLUID_BOTTLE.get()
        );
    }

    private static int getBottleTint(ItemStack stack, int tintIndex) {
        if (tintIndex != 1) return 0xFFFFFF;

        FluidStack fs = FluidBottleItem.getFluid(stack);
        if (fs.isEmpty()) return 0xFFFFFF;

        ResourceLocation still = stillTextureOf(fs);
        if (still == null) return 0xFFFFFF;

        int argb = FluidTintCache.getTintFromStill(still);
        return argb & 0x00FFFFFF;
    }

    private static ResourceLocation stillTextureOf(FluidStack fs) {
        if (fs.getFluid().isSame(CaneCraftFluids.SOURCE_CANE_JUICE.get())) return CaneCraftFluidTypes.CANE_JUICE_STILL_RL;
        if (fs.getFluid().isSame(CaneCraftFluids.SOURCE_CANE_SYRUP.get())) return CaneCraftFluidTypes.CANE_SYRUP_STILL_RL;
        if (fs.getFluid().isSame(CaneCraftFluids.SOURCE_MOLASSES.get())) return CaneCraftFluidTypes.MOLASSES_STILL_RL;
        return null;
    }
}