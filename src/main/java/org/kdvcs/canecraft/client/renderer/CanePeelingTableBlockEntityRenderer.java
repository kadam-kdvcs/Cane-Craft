package org.kdvcs.canecraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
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

        poseStack.pushPose();

        poseStack.translate(0.5, 0.0, 0.5);
        poseStack.translate(0.0, 1.0 + 0.001f, 0.0);

        float s = 0.75f;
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