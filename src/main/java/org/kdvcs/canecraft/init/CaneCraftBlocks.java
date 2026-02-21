package org.kdvcs.canecraft.init;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.kdvcs.canecraft.CaneCraft;
import org.kdvcs.canecraft.block.entity.BoilingPotBlock;
import org.kdvcs.canecraft.block.entity.JuicerBlock;

import java.util.function.Supplier;

public class CaneCraftBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, CaneCraft.MODID);


    //region Block Registration
    public static final RegistryObject<Block> JUICER = registerBlock("juicer", JuicerBlock::new);
    public static final RegistryObject<Block> BOILING_POT = registerBlock("boiling_pot", BoilingPotBlock::new);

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
