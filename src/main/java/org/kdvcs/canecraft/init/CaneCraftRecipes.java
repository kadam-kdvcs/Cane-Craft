package org.kdvcs.canecraft.init;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.kdvcs.canecraft.CaneCraft;
import org.kdvcs.canecraft.recipe.BoilingPotRecipe;
import org.kdvcs.canecraft.recipe.JuicerRecipe;

public class CaneCraftRecipes {

    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, CaneCraft.MODID);

    //region Serializers Registration
    public static final RegistryObject<RecipeSerializer<JuicerRecipe>> JUICER_SERIALIZER =
            SERIALIZERS.register("juicer", () -> JuicerRecipe.Serializer.INSTANCE);
    public static final RegistryObject<RecipeSerializer<BoilingPotRecipe>> BOILING_POT_SERIALIZER =
            SERIALIZERS.register("boiling_pot", () -> BoilingPotRecipe.Serializer.INSTANCE);
    //endregion

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, CaneCraft.MODID);

    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
        RECIPE_TYPES.register(eventBus);
    }
}
