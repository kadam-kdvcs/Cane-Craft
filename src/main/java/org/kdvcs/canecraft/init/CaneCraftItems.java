package org.kdvcs.canecraft.init;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.kdvcs.canecraft.CaneCraft;
import org.kdvcs.canecraft.item.base.BottledDrinkItem;
import org.kdvcs.canecraft.item.food.CaneCraftFood;

import java.util.function.Consumer;
import java.util.function.Function;

public class CaneCraftItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, CaneCraft.MODID);

    //registration area

    //drinks
    public static final RegistryObject<Item> CANE_JUICE = registerItem("cane_juice",
            p -> BottledDrinkItem.glassBottle(
                    p.stacksTo(16),
                    () -> new FoodProperties.Builder()
                            .nutrition(2)
                            .saturationMod(0.4f)
                            .alwaysEat()
                            .build()
            )
    );

    public static final RegistryObject<Item> MOLASSES = registerItem("molasses",
            p -> BottledDrinkItem.glassBottle(
                    p.stacksTo(16),
                    () -> new FoodProperties.Builder()
                            .nutrition(3)
                            .saturationMod(0.7f)
                            .alwaysEat()
                            .build(),
                    () -> SoundEvents.HONEY_DRINK
            )
    );

    //materials
    public static final RegistryObject<Item> BAGASSE = registerItem("bagasse");

    //food
    public static final RegistryObject<Item> BROWN_SUGAR = registerFoodItem("brown_sugar", CaneCraftFood.BROWN_SUGAR);

    //end region


    private static RegistryObject<Item> registerItem(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }

    private static RegistryObject<Item> registerItem(String name, Function<Item.Properties, Item> factory) {
        return ITEMS.register(name, () -> factory.apply(new Item.Properties()));
    }

    private static RegistryObject<Item> registerSimplePropItem(String name, Consumer<Item.Properties> propertiesModifier) {
        return ITEMS.register(name, () -> {
            Item.Properties props = new Item.Properties();
            propertiesModifier.accept(props);
            return new Item(props);
        });
    }

    private static RegistryObject<Item> registerFoodItem(String name, FoodProperties food) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().food(food)));
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
