package org.kdvcs.canecraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;
import org.kdvcs.canecraft.blockentity.BoilingPotBlockEntity;

public class BoilingPotBlockEntityRenderer implements BlockEntityRenderer<BoilingPotBlockEntity> {

    public BoilingPotBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(BoilingPotBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {

        ItemStack item = be.getClientRenderItem();
        if (!item.isEmpty()) {
            poseStack.pushPose();

            float y = (4f / 16f) + 0.0015f;
            poseStack.translate(0.5f, y, 0.5f);
            poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90f));

            float s = 0.35f;
            poseStack.scale(s, s, s);

            Minecraft.getInstance().getItemRenderer().renderStatic(
                    item,
                    net.minecraft.world.item.ItemDisplayContext.GROUND,
                    packedLight,
                    OverlayTexture.NO_OVERLAY,
                    poseStack,
                    buffer,
                    be.getLevel(),
                    (int) be.getBlockPos().asLong()
            );

            poseStack.popPose();
        }

        FluidStack from = be.getClientRenderFrom();
        if (from.isEmpty()) return;

        int cap = be.getTankCapacity();
        if (cap <= 0) return;

        float fill = Math.min(1f, from.getAmount() / (float) cap);
        if (fill <= 0.001f) return;

        float inset = 0.01f;
        float airGap = 0.03f;

        float x1 = (2f / 16f) + inset;
        float z1 = (2f / 16f) + inset;
        float x2 = (14f / 16f) - inset;
        float z2 = (14f / 16f) - inset;

        float yBottom = (4f / 16f) + inset;
        float yTopMax = (16f / 16f) - airGap;

        float y2 = yBottom + (yTopMax - yBottom) * fill;
        float y1 = yBottom;

        float blend = be.getClientBlend(partialTick);
        FluidStack to = be.getClientRenderTo();

        poseStack.pushPose();

        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS));

        FluidStack previewTo = be.getClientPreviewTo();
        if (!previewTo.isEmpty()) {
            renderFluidCuboid(poseStack, vc, previewTo, x1, y1, z1, x2, y2, z2, packedLight, 0.02f);
        }

        renderFluidCuboid(poseStack, vc, from, x1, y1, z1, x2, y2, z2, packedLight, 1f - blend);

        if (!to.isEmpty() && blend > 0.001f) {
            renderFluidCuboid(poseStack, vc, to, x1, y1, z1, x2, y2, z2, packedLight, blend);
        }

        poseStack.popPose();
    }

    private static void renderFluidCuboid(PoseStack ps, VertexConsumer vc, FluidStack fs,
                                          float x1, float y1, float z1, float x2, float y2, float z2,
                                          int light, float alphaMul) {

        IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(fs.getFluid());
        ResourceLocation stillTex = ext.getStillTexture(fs);
        int tint = ext.getTintColor(fs);

        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
                .apply(stillTex);

        float a = ((tint >> 24) & 0xFF) / 255f;
        float r = ((tint >> 16) & 0xFF) / 255f;
        float g = ((tint >> 8) & 0xFF) / 255f;
        float b = (tint & 0xFF) / 255f;

        a = Math.min(a, 0.85f) * alphaMul;

        drawFluidCuboid(ps, vc, sprite, x1, y1, z1, x2, y2, z2, r, g, b, a, light);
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
                r,g,b,a, light,
                0, 0, -1);

        putQuad(vc, pose,
                x2, y1, z2,  x1, y1, z2,  x1, y2, z2,  x2, y2, z2,
                u0, v1, u1, v1, u1, v0, u0, v0,
                r,g,b,a, light,
                0, 0, 1);

        putQuad(vc, pose,
                x1, y1, z2,  x1, y1, z1,  x1, y2, z1,  x1, y2, z2,
                u0, v1, u1, v1, u1, v0, u0, v0,
                r,g,b,a, light,
                -1, 0, 0);

        putQuad(vc, pose,
                x2, y1, z1,  x2, y1, z2,  x2, y2, z2,  x2, y2, z1,
                u0, v1, u1, v1, u1, v0, u0, v0,
                r,g,b,a, light,
                1, 0, 0);

        putQuad(vc, pose,
                x1, y2, z1,  x2, y2, z1,  x2, y2, z2,  x1, y2, z2,
                u0, v0, u1, v0, u1, v1, u0, v1,
                r,g,b,a, light,
                0, 1, 0);

        putQuad(vc, pose,
                x1, y1, z2,  x2, y1, z2,  x2, y1, z1,  x1, y1, z1,
                u0, v0, u1, v0, u1, v1, u0, v1,
                r,g,b,a, light,
                0, -1, 0);
    }

    private static void putQuad(VertexConsumer vc, org.joml.Matrix4f pose,
                                float x0, float y0, float z0,
                                float x1, float y1, float z1,
                                float x2, float y2, float z2,
                                float x3, float y3, float z3,
                                float u0, float v0, float u1, float v1, float u2, float v2, float u3, float v3,
                                float r, float g, float b, float a, int light,
                                float nx, float ny, float nz) {

        vc.vertex(pose, x0, y0, z0).color(r, g, b, a).uv(u0, v0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(nx, ny, nz).endVertex();
        vc.vertex(pose, x1, y1, z1).color(r, g, b, a).uv(u1, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(nx, ny, nz).endVertex();
        vc.vertex(pose, x2, y2, z2).color(r, g, b, a).uv(u2, v2).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(nx, ny, nz).endVertex();
        vc.vertex(pose, x3, y3, z3).color(r, g, b, a).uv(u3, v3).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(nx, ny, nz).endVertex();
    }
}