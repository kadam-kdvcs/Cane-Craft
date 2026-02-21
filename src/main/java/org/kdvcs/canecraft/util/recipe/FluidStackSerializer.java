package org.kdvcs.canecraft.util.recipe;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.fluids.FluidStack;

public class FluidStackSerializer {

    public static FluidStack readFluid(JsonObject json) {

        if (json.has("type")) {
            String type = GsonHelper.getAsString(json, "type");
            if (!"fluid".equals(type)) {
                throw new IllegalArgumentException("Unsupported result type: " + type);
            }

            JsonObject normalized = new JsonObject();
            normalized.add("FluidName", json.get("fluid"));
            normalized.add("Amount", json.get("amount"));
            if (json.has("nbt")) normalized.add("NBT", json.get("nbt"));

            return FluidStack.CODEC.decode(JsonOps.INSTANCE, normalized)
                    .result()
                    .orElseThrow(() -> new IllegalArgumentException("Invalid fluid json: " + json))
                    .getFirst();
        }

        return FluidStack.CODEC.decode(JsonOps.INSTANCE, json)
                .result()
                .orElseThrow(() -> new IllegalArgumentException("Invalid legacy fluid json: " + json))
                .getFirst();
    }
}