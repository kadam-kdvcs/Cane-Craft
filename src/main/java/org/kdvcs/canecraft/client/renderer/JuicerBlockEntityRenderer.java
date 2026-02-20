package org.kdvcs.canecraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.kdvcs.canecraft.block.entity.JuicerBlock;
import org.kdvcs.canecraft.blockentity.JuicerBlockEntity;

public class JuicerBlockEntityRenderer implements BlockEntityRenderer<JuicerBlockEntity> {

    public JuicerBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(JuicerBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {

        ItemStack stack = be.getItemHandler().getStackInSlot(0);
        if (stack.isEmpty()) return;

        poseStack.pushPose();
        poseStack.translate(0.5, 15.0 / 16.0, 0.5);

        Direction facing = be.getBlockState().getValue(JuicerBlock.FACING);
        float yRot = switch (facing) {
            case NORTH -> 180f;
            case WEST -> 90f;
            case EAST -> -90f;
            default -> 0f;
        };
        poseStack.mulPose(Axis.YP.rotationDegrees(yRot));

        boolean working = be.getBlockState().getValue(JuicerBlock.WORKING);
        if (working) {
            poseStack.mulPose(Axis.YP.rotationDegrees(be.getClientSpin(partialTick)));
        }

        poseStack.scale(0.35f, 0.35f, 0.35f);

        Minecraft.getInstance().getItemRenderer().renderStatic(
                stack,
                ItemDisplayContext.FIXED,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                buffer,
                be.getLevel(),
                0
        );

        poseStack.popPose();
    }
}