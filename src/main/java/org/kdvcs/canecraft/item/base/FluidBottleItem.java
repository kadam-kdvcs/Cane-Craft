package org.kdvcs.canecraft.item.base;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;
import org.kdvcs.canecraft.fluid.CaneCraftFluids;
import org.kdvcs.canecraft.util.cap.FluidBottleCapProvider;

import java.util.List;

public class FluidBottleItem extends Item {
    public static final int CAPACITY = 250;
    private static final String TAG = "Fluid";

    public FluidBottleItem(Properties props) {
        super(props.stacksTo(16));
    }

    @Override
    public @Nullable ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return new FluidBottleCapProvider(
                stack,
                CAPACITY,
                false,
                null,
                null,
                () -> this
        );
    }

    public static FluidStack getFluid(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(TAG)) return FluidStack.EMPTY;
        return FluidStack.loadFluidStackFromNBT(tag.getCompound(TAG));
    }

    @Override
    public void appendHoverText(ItemStack stack,
                                @Nullable Level level,
                                List<Component> tooltip,
                                TooltipFlag flag) {
        FluidStack fs = getFluid(stack);
        if (fs.isEmpty()) {
            tooltip.add(Component.translatable("tooltip.canecraft.fluid_bottle.empty")
                    .withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable(
                    "tooltip.canecraft.fluid_bottle.contains",
                    fs.getDisplayName(),
                    fs.getAmount()
            ).withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public boolean isEdible() {
        return true;
    }

    //FOOD PROPERTIES FOR EACH DRINK
    @Override
    public @Nullable FoodProperties getFoodProperties(ItemStack stack, @Nullable LivingEntity entity) {
        FluidStack fs = getFluid(stack);
        if (fs.isEmpty()) return null;

        if (fs.getFluid().isSame(CaneCraftFluids.SOURCE_CANE_JUICE.get())) {
            return new FoodProperties.Builder()
                    .nutrition(2)
                    .saturationMod(0.4f)
                    .alwaysEat()
                    .build();
        }

        if (fs.getFluid().isSame(CaneCraftFluids.SOURCE_CANE_SYRUP.get())) {
            return new FoodProperties.Builder()
                    .nutrition(2)
                    .saturationMod(0.6f)
                    .alwaysEat()
                    .build();
        }

        if (fs.getFluid().isSame(CaneCraftFluids.SOURCE_MOLASSES.get())) {
            return new FoodProperties.Builder()
                    .nutrition(3)
                    .saturationMod(0.7f)
                    .alwaysEat()
                    .build();
        }

        return null;
    }

    private int getDrinkDuration(ItemStack stack) {
        FluidStack fs = getFluid(stack);
        if (fs.isEmpty()) return 0;

        if (fs.getFluid().isSame(CaneCraftFluids.SOURCE_CANE_JUICE.get())) return 24;
        if (fs.getFluid().isSame(CaneCraftFluids.SOURCE_CANE_SYRUP.get())) return 48;
        if (fs.getFluid().isSame(CaneCraftFluids.SOURCE_MOLASSES.get())) return 64;

        return 0;
    }

    private SoundEvent getDrinkSound(ItemStack stack) {
        FluidStack fs = getFluid(stack);
        if (fs.getFluid().isSame(CaneCraftFluids.SOURCE_CANE_SYRUP.get())) return SoundEvents.HONEY_DRINK;
        if (fs.getFluid().isSame(CaneCraftFluids.SOURCE_MOLASSES.get())) return SoundEvents.HONEY_DRINK;
        return SoundEvents.GENERIC_DRINK;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        int d = getDrinkDuration(stack);
        return d <= 0 ? 0 : d;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        FoodProperties food = getFoodProperties(stack, player);
        if (food == null) {
            return InteractionResultHolder.pass(stack);
        }

        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public SoundEvent getDrinkingSound() {
        return SoundEvents.EMPTY;
    }

    @Override
    public SoundEvent getEatingSound() {
        return SoundEvents.EMPTY;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        super.onUseTick(level, entity, stack, remainingUseDuration);
        if (remainingUseDuration % 4 == 0) {
            SoundEvent sound = getDrinkSound(stack);

            if (!level.isClientSide()) {
                level.playSound(
                        null,
                        entity.getX(), entity.getY(), entity.getZ(),
                        sound,
                        SoundSource.PLAYERS,
                        0.5F,
                        level.getRandom().nextFloat() * 0.1F + 0.9F
                );
            }
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        FoodProperties food = getFoodProperties(stack, entity);
        if (food == null) return stack;

        ItemStack result = super.finishUsingItem(stack, level, entity);

        if (!level.isClientSide()) {
            entity.playSound(getDrinkSound(stack), 1.0f, 1.0f);
        }

        if (entity instanceof Player player && !player.getAbilities().instabuild) {
            ItemStack empty = new ItemStack(this);

            if (result.isEmpty()) {
                return empty;
            }

            if (!player.getInventory().add(empty)) {
                player.drop(empty, false);
            }
        }

        return result;
    }

    @Override
    public Component getName(ItemStack stack) {
        FluidStack fs = getFluid(stack);
        if (fs.isEmpty()) {
            return super.getName(stack);
        }

        return Component.translatable("item.canecraft.fluid_bottle.filled", fs.getDisplayName());
    }
}