package org.kdvcs.canecraft.item.base;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

public class BottledDrinkItem extends Item {

    private final Supplier<Item> emptyBottle;
    private final int useDuration;
    private final Supplier<SoundEvent> drinkingSound;

    public BottledDrinkItem(Properties properties,
                            Supplier<FoodProperties> food,
                            Supplier<Item> emptyBottle,
                            int useDuration,
                            Supplier<SoundEvent> drinkingSound) {
        super(properties.food(food.get()));
        this.emptyBottle = emptyBottle;
        this.useDuration = useDuration;
        this.drinkingSound = drinkingSound;
    }

    public BottledDrinkItem(Properties properties,
                            int nutrition,
                            float saturation,
                            boolean alwaysEat,
                            Supplier<Item> emptyBottle,
                            int useDuration,
                            Supplier<SoundEvent> drinkingSound) {
        this(properties,
                () -> {
                    FoodProperties.Builder b = new FoodProperties.Builder()
                            .nutrition(nutrition)
                            .saturationMod(saturation);
                    if (alwaysEat) b.alwaysEat();
                    return b.build();
                },
                emptyBottle,
                useDuration,
                drinkingSound);
    }

    public static BottledDrinkItem glassBottle(Properties properties, Supplier<FoodProperties> food) {
        return new BottledDrinkItem(properties, food, () -> Items.GLASS_BOTTLE, 32, () -> SoundEvents.GENERIC_DRINK);
    }

    public static BottledDrinkItem glassBottle(Properties properties, Supplier<FoodProperties> food, Supplier<SoundEvent> drinkingSound) {
        return new BottledDrinkItem(properties, food, () -> Items.GLASS_BOTTLE, 32, drinkingSound);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return useDuration;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public SoundEvent getDrinkingSound() {
        return drinkingSound.get();
    }

    @Override
    public SoundEvent getEatingSound() {
        return drinkingSound.get();
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {

        ItemStack result = super.finishUsingItem(stack, level, entity);

        if (!(entity instanceof Player player)) {
            return playerResultFallback(stack);
        }

        if (player.getAbilities().instabuild) {
            return result;
        }

        ItemStack bottle = new ItemStack(emptyBottle.get());

        if (result.isEmpty()) {
            return bottle;
        }

        if (!player.getInventory().add(bottle)) {
            player.drop(bottle, false);
        }

        return result;
    }

    private ItemStack playerResultFallback(ItemStack stack) {
        if (stack.isEmpty()) return new ItemStack(emptyBottle.get());
        return stack;
    }
}