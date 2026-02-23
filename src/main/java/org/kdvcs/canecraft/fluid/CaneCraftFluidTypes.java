package org.kdvcs.canecraft.fluid;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.common.SoundAction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.joml.Vector3f;
import org.kdvcs.canecraft.CaneCraft;

public class CaneCraftFluidTypes {

    //region Fluid Textures
    public static final ResourceLocation CANE_JUICE_STILL_RL = new ResourceLocation(CaneCraft.MODID, "block/fluid/cane_juice_still");
    public static final ResourceLocation CANE_JUICE_FLOWING_RL = new ResourceLocation(CaneCraft.MODID, "block/fluid/cane_juice_still");
    public static final ResourceLocation CANE_JUICE_OVERLAY_RL = new ResourceLocation(CaneCraft.MODID, "block/fluid/cane_juice_still");

    public static final ResourceLocation CANE_SYRUP_STILL_RL = new ResourceLocation(CaneCraft.MODID, "block/fluid/cane_syrup_still");
    public static final ResourceLocation CANE_SYRUP_FLOWING_RL = new ResourceLocation(CaneCraft.MODID, "block/fluid/cane_syrup_still");
    public static final ResourceLocation CANE_SYRUP_OVERLAY_RL = new ResourceLocation(CaneCraft.MODID, "block/fluid/cane_syrup_still");

    public static final ResourceLocation MOLASSES_STILL_RL = new ResourceLocation(CaneCraft.MODID, "block/fluid/molasses_still");
    public static final ResourceLocation MOLASSES_FLOWING_RL = new ResourceLocation(CaneCraft.MODID, "block/fluid/molasses_still");
    public static final ResourceLocation MOLASSES_OVERLAY_RL = new ResourceLocation(CaneCraft.MODID, "block/fluid/molasses_still");
    //endregion

    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, CaneCraft.MODID);

    private static RegistryObject<FluidType> register(String name,
                                                      ResourceLocation stillTexture,
                                                      ResourceLocation flowingTexture,
                                                      ResourceLocation overlayTexture,
                                                      int colorARGB,
                                                      Vector3f fogColor,
                                                      FluidType.Properties properties) {
        return FLUID_TYPES.register(name, () -> new BaseFluidType(
                stillTexture, flowingTexture, overlayTexture,
                colorARGB, fogColor, properties));
    }

    //region Fluid Types
    public static final RegistryObject<FluidType> CANE_JUICE_TYPE = register(
            "cane_juice_fluid",
            CANE_JUICE_STILL_RL,
            CANE_JUICE_FLOWING_RL,
            CANE_JUICE_OVERLAY_RL,
            0xFFFFFFFF,
            new Vector3f(1.0f, 1.0f, 1.0f),
            FluidType.Properties.create().lightLevel(2).density(100).viscosity(20).canSwim(false).canPushEntity(false)
                    .sound(SoundAction.get("drink"), SoundEvents.HONEY_DRINK)
    );

    public static final RegistryObject<FluidType> CANE_SYRUP_TYPE = register(
            "cane_syrup_fluid",
            CANE_SYRUP_STILL_RL,
            CANE_SYRUP_FLOWING_RL,
            CANE_SYRUP_OVERLAY_RL,
            0xFFFFFFFF,
            new Vector3f(1.0f, 1.0f, 1.0f),
            FluidType.Properties.create().lightLevel(2).density(100).viscosity(20).canSwim(false).canPushEntity(false)
                    .sound(SoundAction.get("drink"), SoundEvents.HONEY_DRINK)
    );

    public static final RegistryObject<FluidType> MOLASSES_TYPE = register(
            "molasses_fluid",
            MOLASSES_STILL_RL,
            MOLASSES_FLOWING_RL,
            MOLASSES_OVERLAY_RL,
            0xFFFFFFFF,
            new Vector3f(1.0f, 1.0f, 1.0f),
            FluidType.Properties.create().lightLevel(2).density(100).viscosity(20).canSwim(false).canPushEntity(false)
                    .sound(SoundAction.get("drink"), SoundEvents.HONEY_DRINK)
    );
    //endregion

    public static void register(IEventBus eventBus) {
        FLUID_TYPES.register(eventBus);
    }
}
