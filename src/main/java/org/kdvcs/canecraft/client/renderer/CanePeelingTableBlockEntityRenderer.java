package org.kdvcs.canecraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import org.kdvcs.canecraft.block.entity.CanePeelingTableBlock;
import org.kdvcs.canecraft.blockentity.CanePeelingTableBlockEntity;
import org.kdvcs.canecraft.init.CaneCraftBlocks;
import org.kdvcs.canecraft.init.CaneCraftItems;

public class CanePeelingTableBlockEntityRenderer implements BlockEntityRenderer<CanePeelingTableBlockEntity> {

    public CanePeelingTableBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(CanePeelingTableBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {

        BlockState top = getTopState(be);
        if (top == null) return;

        int light = packedLight;
        if (be.getLevel() != null) {
            BlockPos lp = be.getBlockPos().above();
            light = LevelRenderer.getLightColor(be.getLevel(), lp);
        }

        final float cx = 8f / 16f;
        final float cz = 8f / 16f;
        final float yTopPlate = 7f / 16f; // top_plate: y=6..7
        final float eps = 0.0015f;

        final float s = 0.43f;

        Direction facing = Direction.NORTH;
        if (be.getLevel() != null) {
            BlockState state = be.getBlockState();
            if (state.hasProperty(CanePeelingTableBlock.FACING)) {
                facing = state.getValue(CanePeelingTableBlock.FACING);
            }
        }

        float rotY = switch (facing) {
            case EAST -> 90f;
            case SOUTH -> 180f;
            case WEST -> 270f;
            default -> 0f;
        };

        poseStack.pushPose();

        poseStack.translate(cx, yTopPlate + eps, cz);
        poseStack.mulPose(Axis.YP.rotationDegrees(rotY));

        poseStack.scale(s, s, s);
        poseStack.translate(-0.5f, 0.0f, -0.5f);

        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                top,
                poseStack,
                buffer,
                light,
                OverlayTexture.NO_OVERLAY
        );

        poseStack.popPose();
    }

    private static BlockState getTopState(CanePeelingTableBlockEntity be) {
        ItemStack stack = be.getTopItem();
        if (stack.isEmpty()) return null;

        if (stack.is(Items.SUGAR_CANE)) {
            return CaneCraftBlocks.CANE_PILE_RAW.get().defaultBlockState();
        }

        if (stack.is(CaneCraftItems.PEELED_SUGAR_CANE.get())) {
            return CaneCraftBlocks.CANE_PILE_PEELED.get().defaultBlockState();
        }

        return null;
    }
}