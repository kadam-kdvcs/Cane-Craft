package org.kdvcs.canecraft.recipe;

import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;
import org.kdvcs.canecraft.CaneCraft;
import org.kdvcs.canecraft.util.recipe.FluidStackSerializer;

public class BoilingPotRecipe implements Recipe<SimpleContainer> {

    private final ResourceLocation id;
    private final FluidStack from;
    private final FluidStack to;
    private final int maxProgress;
    private final HeatRequirement heat;

    private final ItemStack outputItem;

    public BoilingPotRecipe(ResourceLocation id,
                            FluidStack from,
                            FluidStack to,
                            int maxProgress,
                            HeatRequirement heat,
                            ItemStack outputItem) {
        this.id = id;
        this.from = from;
        this.to = to;
        this.maxProgress = maxProgress;
        this.heat = heat;
        this.outputItem = outputItem == null ? ItemStack.EMPTY : outputItem;
    }

    public ItemStack getOutputItem() {
        return outputItem;
    }

    public boolean matches(FluidStack inputFull, HeatType heatType) {
        if (inputFull.isEmpty()) return false;

        if (inputFull.getAmount() != from.getAmount()) return false;
        if (inputFull.getFluid() != from.getFluid()) return false;

        return heat.matches(heatType);
    }

    public FluidStack getFrom() {
        return from;
    }

    public FluidStack getTo() {
        return to;
    }

    public int getMaxProgress() {
        return maxProgress;
    }

    public HeatRequirement getHeat() {
        return heat;
    }

    @Override
    public boolean matches(SimpleContainer container, Level level) {
        return false;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.create();
    }

    @Override
    public ItemStack assemble(SimpleContainer container, RegistryAccess registryAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public RecipeType<?> getType() {
        return Type.INSTANCE;
    }

    public static class Type implements RecipeType<BoilingPotRecipe> {
        private Type() {}
        public static final Type INSTANCE = new Type();
        public static final String ID = "boiling_pot";
    }

    public static class Serializer implements RecipeSerializer<BoilingPotRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final ResourceLocation ID =
                new ResourceLocation(CaneCraft.MODID, "boiling_pot");

        @Override
        public BoilingPotRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
            JsonObject fromObj = GsonHelper.getAsJsonObject(json, "from");
            JsonObject toObj = GsonHelper.getAsJsonObject(json, "to");

            FluidStack from = FluidStackSerializer.readFluid(fromObj);
            FluidStack to = FluidStackSerializer.readFluid(toObj);

            int maxProgress = GsonHelper.getAsInt(json, "maxProgress", 200);

            HeatRequirement heat = HeatRequirement.fromJson(
                    GsonHelper.getAsJsonObject(json, "heat"));

            ItemStack outputItem = ItemStack.EMPTY;
            if (json.has("outputItem")) {
                outputItem = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "outputItem"));
            }

            return new BoilingPotRecipe(recipeId, from, to, maxProgress, heat, outputItem);
        }

        @Override
        public @Nullable BoilingPotRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            FluidStack from = buf.readFluidStack();
            FluidStack to = buf.readFluidStack();
            int maxProgress = buf.readInt();
            HeatRequirement heat = HeatRequirement.fromNetwork(buf);
            ItemStack outputItem = buf.readItem();
            return new BoilingPotRecipe(id, from, to, maxProgress, heat, outputItem);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, BoilingPotRecipe recipe) {
            buf.writeFluidStack(recipe.from);
            buf.writeFluidStack(recipe.to);
            buf.writeInt(recipe.maxProgress);
            recipe.heat.toNetwork(buf);
            buf.writeItem(recipe.outputItem);
        }
    }

    public enum HeatType {
        NONE,
        CAMPFIRE,
        SOUL_CAMPFIRE
    }

    public record HeatRequirement(String type) {

        public boolean matches(HeatType actual) {
            if ("any_campfire".equals(type)) {
                return actual == HeatType.CAMPFIRE || actual == HeatType.SOUL_CAMPFIRE;
            }
            if ("campfire".equals(type)) return actual == HeatType.CAMPFIRE;
            if ("soul_campfire".equals(type)) return actual == HeatType.SOUL_CAMPFIRE;
            return false;
        }

        public static HeatRequirement fromJson(JsonObject json) {
            String type = GsonHelper.getAsString(json, "type", "any_campfire");
            return new HeatRequirement(type);
        }

        public static HeatRequirement fromNetwork(FriendlyByteBuf buf) {
            return new HeatRequirement(buf.readUtf());
        }

        public void toNetwork(FriendlyByteBuf buf) {
            buf.writeUtf(type);
        }
    }
}