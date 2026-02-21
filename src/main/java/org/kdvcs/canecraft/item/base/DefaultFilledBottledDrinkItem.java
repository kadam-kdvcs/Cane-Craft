package org.kdvcs.canecraft.item.base;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;
import org.kdvcs.canecraft.util.cap.FluidBottleCapProvider;

import java.util.function.Supplier;

public class DefaultFilledBottledDrinkItem extends BottledDrinkItem {

    private final Supplier<FluidStack> defaultFluid;
    private final Supplier<Item> emptyBottle;

    public DefaultFilledBottledDrinkItem(Properties properties,
                                         Supplier<FoodProperties> food,
                                         Supplier<Item> emptyBottle,
                                         int useDuration,
                                         Supplier<SoundEvent> drinkingSound,
                                         Supplier<FluidStack> defaultFluid) {
        super(properties, food, emptyBottle, useDuration, drinkingSound);
        this.defaultFluid = defaultFluid;
        this.emptyBottle = emptyBottle;
    }

    @Override
    public @Nullable ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return new FluidBottleCapProvider(
                stack,
                FluidBottleItem.CAPACITY,
                false,
                defaultFluid,
                fs -> {
                    FluidStack df = defaultFluid.get();
                    return !df.isEmpty() && !fs.isEmpty() && fs.getFluid().isSame(df.getFluid());
                },
                emptyBottle
        );
    }
}