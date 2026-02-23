package org.kdvcs.canecraft.block.display;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class CanePileRawBlock extends Block {
    public CanePileRawBlock() {
        super(BlockBehaviour.Properties.of()
                .noOcclusion()
                .strength(0.2f)
                .noLootTable()
        );
    }
}