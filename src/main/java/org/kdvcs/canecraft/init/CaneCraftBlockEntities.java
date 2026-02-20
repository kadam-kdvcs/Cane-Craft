package org.kdvcs.canecraft.init;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.kdvcs.canecraft.CaneCraft;
import org.kdvcs.canecraft.blockentity.JuicerBlockEntity;

public class CaneCraftBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, CaneCraft.MODID);

    //registration area
    public static final RegistryObject<BlockEntityType<JuicerBlockEntity>> JUICER_BE =
            BLOCK_ENTITIES.register("juicer_be", () ->
                    BlockEntityType.Builder.of(JuicerBlockEntity::new,
                            CaneCraftBlocks.JUICER.get()).build(null));

    //end region
    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
