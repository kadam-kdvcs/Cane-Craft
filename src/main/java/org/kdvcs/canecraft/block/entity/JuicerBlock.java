package org.kdvcs.canecraft.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;
import org.kdvcs.canecraft.blockentity.JuicerBlockEntity;
import org.kdvcs.canecraft.init.CaneCraftBlockEntities;

public class JuicerBlock extends HorizontalDirectionalBlock implements EntityBlock {

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty WORKING = BooleanProperty.create("working");

    public JuicerBlock() {
        super(Properties.of()
                .strength(2.7f)
                .sound(SoundType.METAL)
                .requiresCorrectToolForDrops()
                .noOcclusion()
        );

        this.registerDefaultState(
                this.stateDefinition.any()
                        .setValue(FACING, Direction.NORTH)
                        .setValue(WORKING, false)
        );
    }

    private static final VoxelShape SHAPE_COMMON = Shapes.or(
            Block.box(3.475, 0.0,  3.45,  12.575, 8.4,  12.55),
            Block.box(3.475, 8.4,  3.45,  12.575, 20.3, 12.55)
    );

    private static final VoxelShape HANDLE_NORTH = Block.box(0.675, 10.2, 7.3,   3.475, 17.2, 8.7);
    private static final VoxelShape HANDLE_SOUTH = Block.box(12.525, 10.2, 7.3,  15.325, 17.2, 8.7);
    private static final VoxelShape HANDLE_EAST  = Block.box(7.3,  10.2, 0.675,  8.7,   17.2, 3.475);
    private static final VoxelShape HANDLE_WEST  = Block.box(7.3,  10.2, 12.525, 8.7,   17.2, 15.325);

    private static VoxelShape shapeFor(BlockState state) {
        return switch (state.getValue(FACING)) {
            case NORTH -> Shapes.or(SHAPE_COMMON, HANDLE_SOUTH);
            case SOUTH -> Shapes.or(SHAPE_COMMON, HANDLE_NORTH);
            case EAST  -> Shapes.or(SHAPE_COMMON, HANDLE_WEST);
            case WEST  -> Shapes.or(SHAPE_COMMON, HANDLE_EAST);
            default -> Shapes.or(SHAPE_COMMON, HANDLE_NORTH);
        };
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state);
    }

    @Override
    public VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return shapeFor(state);
    }

    @Override
    public void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pIsMoving) {
        if (pState.getBlock() != pNewState.getBlock()) {
            BlockEntity blockEntity = pLevel.getBlockEntity(pPos);
            if (blockEntity instanceof JuicerBlockEntity) {
                ((JuicerBlockEntity) blockEntity).drops();
            }
        }
        super.onRemove(pState, pLevel, pPos, pNewState, pIsMoving);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos,
                                 Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide()) {
            BlockEntity entity = level.getBlockEntity(pos);
            if (entity instanceof JuicerBlockEntity juicer) {
                NetworkHooks.openScreen((ServerPlayer) player, juicer, pos);
            } else {
                throw new IllegalStateException("Our Container provider is missing!");
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(WORKING, false);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WORKING);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new JuicerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return type == CaneCraftBlockEntities.JUICER_BE.get()
                ? (lvl, p, st, be) -> ((JuicerBlockEntity) be).tick(lvl, p, st)
                : null;
    }
}