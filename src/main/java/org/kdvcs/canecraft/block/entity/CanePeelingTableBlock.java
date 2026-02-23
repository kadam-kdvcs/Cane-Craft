package org.kdvcs.canecraft.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.kdvcs.canecraft.blockentity.CanePeelingTableBlockEntity;

import java.util.EnumMap;
import java.util.Map;

public class CanePeelingTableBlock extends Block implements EntityBlock {

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    private static final VoxelShape SHAPE_NORTH = Shapes.or(
            Block.box(2, 0, 2, 14, 6, 14),
            Block.box(2.5, 6, 2.5, 13.5, 7, 13.5),
            Block.box(4, 7, 3, 5, 8, 13),
            Block.box(11, 7, 3, 12, 8, 13),
            Block.box(6.5, 7, 2.5, 9.5, 8.3, 3.3),
            Block.box(7.2, 7.1, 3.8, 8.8, 10.5, 6.2)
    );

    private static final Map<Direction, VoxelShape> SHAPES = makeRotations(SHAPE_NORTH);

    public CanePeelingTableBlock() {
        super(Properties.of()
                .strength(2.4f)
                .sound(SoundType.WOOD)
                .noOcclusion()
        );
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof CanePeelingTableBlockEntity table) {
                table.dropTopItem();
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction playerLook = ctx.getHorizontalDirection();
        return this.defaultBlockState().setValue(FACING, playerLook);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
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

    private static Map<Direction, VoxelShape> makeRotations(VoxelShape north) {
        Map<Direction, VoxelShape> map = new EnumMap<>(Direction.class);
        map.put(Direction.NORTH, north);
        map.put(Direction.EAST, rotateY(north, Direction.EAST));
        map.put(Direction.SOUTH, rotateY(north, Direction.SOUTH));
        map.put(Direction.WEST, rotateY(north, Direction.WEST));
        return map;
    }

    private static VoxelShape rotateY(VoxelShape shape, Direction to) {
        int times = switch (to) {
            case EAST -> 1;
            case SOUTH -> 2;
            case WEST -> 3;
            default -> 0;
        };

        VoxelShape out = shape;
        for (int i = 0; i < times; i++) {
            out = rotateY90(out);
        }
        return out;
    }

    private static VoxelShape rotateY90(VoxelShape shape) {
        VoxelShape[] buffer = new VoxelShape[]{Shapes.empty()};
        shape.toAabbs().forEach(aabb -> {
            double minX = aabb.minX * 16.0;
            double minY = aabb.minY * 16.0;
            double minZ = aabb.minZ * 16.0;
            double maxX = aabb.maxX * 16.0;
            double maxY = aabb.maxY * 16.0;
            double maxZ = aabb.maxZ * 16.0;

            double nMinX = 16.0 - maxZ;
            double nMinZ = minX;
            double nMaxX = 16.0 - minZ;
            double nMaxZ = maxX;

            buffer[0] = Shapes.or(buffer[0], Block.box(nMinX, minY, nMinZ, nMaxX, maxY, nMaxZ));
        });
        return buffer[0];
    }
}