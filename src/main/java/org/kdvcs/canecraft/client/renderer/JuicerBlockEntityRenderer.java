package org.kdvcs.canecraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;
import org.kdvcs.canecraft.block.entity.JuicerBlock;
import org.kdvcs.canecraft.blockentity.JuicerBlockEntity;

public class JuicerBlockEntityRenderer implements BlockEntityRenderer<JuicerBlockEntity> {

    public JuicerBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(JuicerBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        renderItem(be, partialTick, poseStack, buffer, packedLight);
        renderFluidInGlass(be, poseStack, buffer, packedLight);
    }

    private void renderItem(JuicerBlockEntity be, float partialTick, PoseStack poseStack,
                            MultiBufferSource buffer, int packedLight) {
        ItemStack stack = be.getItemHandler().getStackInSlot(0);
        if (stack.isEmpty()) return;

        final double cx = 8.025 / 16.0;
        final double cy = 13.65 / 16.0;
        final double cz = 8.0   / 16.0;

        poseStack.pushPose();

        poseStack.translate(0.5, 0.0, 0.5);

        Direction facing = be.getBlockState().getValue(JuicerBlock.FACING);
        float yRot = switch (facing) {
            case NORTH -> 180f;
            case WEST  -> 90f;
            case EAST  -> -90f;
            default    -> 0f; // SOUTH
        };
        poseStack.mulPose(Axis.YP.rotationDegrees(yRot));

        poseStack.translate((cx - 0.5), cy, (cz - 0.5));

        if (be.getBlockState().getValue(JuicerBlock.WORKING)) {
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

    private void renderFluidInGlass(JuicerBlockEntity be, PoseStack poseStack,
                                    MultiBufferSource buffer, int packedLight) {

        FluidStack fs = be.getFluidStack();
        if (fs.isEmpty()) return;

        int cap = be.getTankCapacity();
        if (cap <= 0) return;

        float fill = Math.min(1f, fs.getAmount() / (float) cap);
        if (fill <= 0.001f) return;

        float inset = 0.01f;
        float airGap = 0.02f;

        float x1 = (3.475f / 16f) + inset;
        float z1 = (3.45f  / 16f) + inset;
        float x2 = (12.575f / 16f) - inset;
        float z2 = (12.55f  / 16f) - inset;

        float yBottom = (8.4f  / 16f) + inset;
        float yTopMax = (18.9f / 16f) - airGap;

        float y2 = yBottom + (yTopMax - yBottom) * fill;
        float y1 = yBottom;

        float itemY = 13.65f / 16f;
        float margin = 0.03f;
        y2 = Math.min(y2, itemY - margin);
        if (y2 <= y1 + 0.001f) return;

        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);

        Direction facing = be.getBlockState().getValue(JuicerBlock.FACING);
        float yRot = switch (facing) {
            case NORTH -> 180f;
            case WEST -> 90f;
            case EAST -> -90f;
            default -> 0f;
        };
        poseStack.mulPose(Axis.YP.rotationDegrees(yRot));

        poseStack.translate(-0.5, 0, -0.5);

        IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(fs.getFluid());
        ResourceLocation stillTex = ext.getStillTexture(fs);
        int tint = ext.getTintColor(fs);

        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
                .apply(stillTex);

        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS));

        float a = ((tint >> 24) & 0xFF) / 255f;
        float r = ((tint >> 16) & 0xFF) / 255f;
        float g = ((tint >> 8) & 0xFF) / 255f;
        float b = (tint & 0xFF) / 255f;

        a = Math.min(a, 0.85f);

        drawFluidCuboid(poseStack, vc, sprite, x1, y1, z1, x2, y2, z2, r, g, b, a, packedLight);

        poseStack.popPose();
    }

    private static void drawFluidCuboid(PoseStack ps, VertexConsumer vc, TextureAtlasSprite sprite,
                                        float x1, float y1, float z1, float x2, float y2, float z2,
                                        float r, float g, float b, float a, int light) {

        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();

        var pose = ps.last().pose();

        putQuad(vc, pose,
                x1, y1, z1,  x2, y1, z1,  x2, y2, z1,  x1, y2, z1,
                u0, v1, u1, v1, u1, v0, u0, v0,
                r,g,b,a, light);

        putQuad(vc, pose,
                x2, y1, z2,  x1, y1, z2,  x1, y2, z2,  x2, y2, z2,
                u0, v1, u1, v1, u1, v0, u0, v0,
                r,g,b,a, light);

        putQuad(vc, pose,
                x1, y1, z2,  x1, y1, z1,  x1, y2, z1,  x1, y2, z2,
                u0, v1, u1, v1, u1, v0, u0, v0,
                r,g,b,a, light);

        putQuad(vc, pose,
                x2, y1, z1,  x2, y1, z2,  x2, y2, z2,  x2, y2, z1,
                u0, v1, u1, v1, u1, v0, u0, v0,
                r,g,b,a, light);

        putQuad(vc, pose,
                x1, y2, z1,  x2, y2, z1,  x2, y2, z2,  x1, y2, z2,
                u0, v0, u1, v0, u1, v1, u0, v1,
                r,g,b,a, light);

        putQuad(vc, pose,
                x1, y2, z2,  x2, y2, z2,  x2, y2, z1,  x1, y2, z1,
                u0, v0, u1, v0, u1, v1, u0, v1,
                r,g,b,a, light);
    }

    private static void putQuad(VertexConsumer vc, org.joml.Matrix4f pose,
                                float x0, float y0, float z0,
                                float x1, float y1, float z1,
                                float x2, float y2, float z2,
                                float x3, float y3, float z3,
                                float u0, float v0, float u1, float v1, float u2, float v2, float u3, float v3,
                                float r, float g, float b, float a, int light) {
        vc.vertex(pose, x0, y0, z0).color(r, g, b, a).uv(u0, v0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0,1,0).endVertex();
        vc.vertex(pose, x1, y1, z1).color(r, g, b, a).uv(u1, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0,1,0).endVertex();
        vc.vertex(pose, x2, y2, z2).color(r, g, b, a).uv(u2, v2).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0,1,0).endVertex();
        vc.vertex(pose, x3, y3, z3).color(r, g, b, a).uv(u3, v3).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0,1,0).endVertex();
    }
}