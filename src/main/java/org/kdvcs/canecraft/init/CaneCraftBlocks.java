package org.kdvcs.canecraft.init;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.kdvcs.canecraft.CaneCraft;
import org.kdvcs.canecraft.block.entity.BoilingPotBlock;
import org.kdvcs.canecraft.block.entity.CanePeelingTableBlock;
import org.kdvcs.canecraft.block.entity.JuicerBlock;

import java.util.function.Supplier;

public class CaneCraftBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, CaneCraft.MODID);

    //region Virtual Block (Only for BERs, don't register BlockItems)
    public static final RegistryObject<Block> CANE_PILE_RAW =
            BLOCKS.register("cane_pile_raw", () -> new Block(BlockBehaviour.Properties.copy(Blocks.SANDSTONE)
                    .strength(0.2f)
                    .noLootTable()
                    .noOcclusion()));
    public static final RegistryObject<Block> CANE_PILE_PEELED =
            BLOCKS.register("cane_pile_peeled", () -> new Block(BlockBehaviour.Properties.copy(Blocks.SANDSTONE)
                    .strength(0.2f)
                    .noLootTable()
                    .noOcclusion()));
    //endregion

    //region Block Registration
    public static final RegistryObject<Block> JUICER = registerBlock("juicer", JuicerBlock::new);
    public static final RegistryObject<Block> BOILING_POT = registerBlock("boiling_pot", BoilingPotBlock::new);
    public static final RegistryObject<Block> CANE_PEELING_TABLE = registerBlock("cane_peeling_table", CanePeelingTableBlock::new);

    //endregion

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block){
        RegistryObject<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> RegistryObject<Item> registerBlockItem(String name, RegistryObject<T> block){
        return CaneCraftItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
