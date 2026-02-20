package org.kdvcs.canecraft.item.food;

import net.minecraft.world.food.FoodProperties;

public class CaneCraftFood {
    //  EFFECT, DURATION, LEVEL (0 REFERS TO 1), POSSIBILITY (DEFAULT AS 1)
    //  1min = 1200tick

    public static final FoodProperties BROWN_SUGAR = new FoodProperties.Builder().nutrition(1).saturationMod(0.5f).fast().build();

}
