package org.kdvcs.canecraft.init;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.kdvcs.canecraft.CaneCraft;
import org.kdvcs.canecraft.blockentity.BoilingPotBlockEntity;
import org.kdvcs.canecraft.blockentity.CanePeelingTableBlockEntity;
import org.kdvcs.canecraft.blockentity.JuicerBlockEntity;

public class CaneCraftBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, CaneCraft.MODID);

    //region BlockEntity Registration
    public static final RegistryObject<BlockEntityType<JuicerBlockEntity>> JUICER_BE =
            BLOCK_ENTITIES.register("juicer_be", () ->
                    BlockEntityType.Builder.of(JuicerBlockEntity::new,
                            CaneCraftBlocks.JUICER.get()).build(null));
    public static final RegistryObject<BlockEntityType<BoilingPotBlockEntity>> BOILING_POT_BE =
            BLOCK_ENTITIES.register("boiling_pot_be", () ->
                    BlockEntityType.Builder.of(BoilingPotBlockEntity::new,
                            CaneCraftBlocks.BOILING_POT.get()).build(null));
    public static final RegistryObject<BlockEntityType<CanePeelingTableBlockEntity>> CANE_PEELING_TABLE_BE =
            BLOCK_ENTITIES.register("cane_peeling_table_be", () ->
                    BlockEntityType.Builder.of(CanePeelingTableBlockEntity::new,
                            CaneCraftBlocks.CANE_PEELING_TABLE.get()).build(null));
    //endregion

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
