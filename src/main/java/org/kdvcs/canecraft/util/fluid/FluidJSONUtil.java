package org.kdvcs.canecraft.util.fluid;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.fluids.FluidStack;

import java.util.Optional;

public class FluidJSONUtil {

    public static FluidStack readFluid(JsonObject json) {
        return FluidStack.CODEC.decode(JsonOps.INSTANCE, json)
                .result()
                .orElseThrow()
                .getFirst();
    }

    public static JsonElement toJson(FluidStack stack) {
        return FluidStack.CODEC.encodeStart(JsonOps.INSTANCE, stack)
                .result()
                .orElseThrow();
    }

    public static Optional<FluidStack> readOptionalFluid(JsonObject json) {
        if (json.has("fluid")) {
            return Optional.of(readFluid(json));
        }
        return Optional.empty();
    }

    public static Optional<TagKey<net.minecraft.world.level.material.Fluid>> readOptionalFluidTag(JsonObject json) {
        if (json.has("fluidTag")) {
            String tagStr = GsonHelper.getAsString(json, "fluidTag");
            return Optional.of(FluidTags.create(new ResourceLocation(tagStr)));
        }
        return Optional.empty();
    }

    public static int readFluidAmount(JsonObject json, int defaultAmount) {
        if (json.has("amount")) {
            return GsonHelper.getAsInt(json, "amount");
        }
        return defaultAmount;
    }
}
