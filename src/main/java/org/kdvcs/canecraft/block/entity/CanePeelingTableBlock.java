package org.kdvcs.canecraft.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;
import org.kdvcs.canecraft.blockentity.CanePeelingTableBlockEntity;

public class CanePeelingTableBlock extends Block implements EntityBlock {

    public CanePeelingTableBlock() {
        super(Properties.of()
                .strength(2.4f)
                .noOcclusion());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CanePeelingTableBlockEntity(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos,
                                 Player player, InteractionHand hand, BlockHitResult hit) {

        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof CanePeelingTableBlockEntity table)) return InteractionResult.PASS;

        if (!level.isClientSide()) {
            table.onUse(player, hand);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}