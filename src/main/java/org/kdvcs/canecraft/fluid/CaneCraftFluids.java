package org.kdvcs.canecraft.fluid;

import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.kdvcs.canecraft.CaneCraft;

public class CaneCraftFluids {
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(ForgeRegistries.FLUIDS, CaneCraft.MODID);
    public static final DeferredRegister<Item> FLUID_ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, CaneCraft.MODID);

    //region Fluid Block Registration
    public static final RegistryObject<FlowingFluid> SOURCE_CANE_JUICE = FLUIDS.register("cane_juice_fluid",
            () -> new ForgeFlowingFluid.Source(CaneCraftFluids.CANE_JUICE_PROPERTIES));
    public static final RegistryObject<FlowingFluid> FLOWING_CANE_JUICE = FLUIDS.register("flowing_cane_juice",
            () -> new ForgeFlowingFluid.Flowing(CaneCraftFluids.CANE_JUICE_PROPERTIES));

    public static final RegistryObject<FlowingFluid> SOURCE_CANE_SYRUP = FLUIDS.register("cane_syrup_fluid",
            () -> new ForgeFlowingFluid.Source(CaneCraftFluids.CANE_SYRUP_PROPERTIES));
    public static final RegistryObject<FlowingFluid> FLOWING_CANE_SYRUP = FLUIDS.register("flowing_cane_syrup",
            () -> new ForgeFlowingFluid.Flowing(CaneCraftFluids.CANE_SYRUP_PROPERTIES));

    public static final RegistryObject<FlowingFluid> SOURCE_MOLASSES = FLUIDS.register("molasses_fluid",
            () -> new ForgeFlowingFluid.Source(CaneCraftFluids.MOLASSES_PROPERTIES));
    public static final RegistryObject<FlowingFluid> FLOWING_MOLASSES = FLUIDS.register("flowing_molasses",
            () -> new ForgeFlowingFluid.Flowing(CaneCraftFluids.MOLASSES_PROPERTIES));
    //endregion

    //region BucketItem & Properties
    public static final RegistryObject<Item> CANE_JUICE_BUCKET =
            FLUID_ITEMS.register("cane_juice_bucket",
                    () -> new BucketItem(SOURCE_CANE_JUICE,
                            new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final ForgeFlowingFluid.Properties CANE_JUICE_PROPERTIES = new ForgeFlowingFluid.Properties(
            CaneCraftFluidTypes.CANE_JUICE_TYPE, SOURCE_CANE_JUICE, FLOWING_CANE_JUICE)
            .slopeFindDistance(8).levelDecreasePerBlock(2)
            .bucket(CANE_JUICE_BUCKET);

    public static final RegistryObject<Item> CANE_SYRUP_BUCKET =
            FLUID_ITEMS.register("cane_syrup_bucket",
                    () -> new BucketItem(SOURCE_CANE_SYRUP,
                            new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final ForgeFlowingFluid.Properties CANE_SYRUP_PROPERTIES = new ForgeFlowingFluid.Properties(
            CaneCraftFluidTypes.CANE_SYRUP_TYPE, SOURCE_CANE_SYRUP, FLOWING_CANE_SYRUP)
            .slopeFindDistance(8).levelDecreasePerBlock(2)
            .bucket(CANE_SYRUP_BUCKET);

    public static final RegistryObject<Item> MOLASSES_BUCKET =
            FLUID_ITEMS.register("molasses_bucket",
                    () -> new BucketItem(SOURCE_MOLASSES,
                            new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final ForgeFlowingFluid.Properties MOLASSES_PROPERTIES = new ForgeFlowingFluid.Properties(
            CaneCraftFluidTypes.MOLASSES_TYPE, SOURCE_MOLASSES, FLOWING_MOLASSES)
            .slopeFindDistance(8).levelDecreasePerBlock(2)
            .bucket(MOLASSES_BUCKET);
    //endregion

    public static void register(IEventBus eventBus) {
        FLUIDS.register(eventBus);
        FLUID_ITEMS.register(eventBus);
    }
}
