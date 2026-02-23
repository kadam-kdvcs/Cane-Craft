package org.kdvcs.canecraft.block.display;

import net.minecraft.world.level.block.Block;

public class CanePilePeeledBlock extends Block {
    public CanePilePeeledBlock() {
        super(Properties.of()
                .noOcclusion()
                .strength(0.2f)
                .noLootTable()
        );
    }
}